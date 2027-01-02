<?php
// Return JSON responses and load DB connection ($pdo)
header('Content-Type: application/json; charset=utf-8');
require_once 'config.php';

// Only allow POST requests
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(['ok' => false, 'error' => 'Method not allowed']);
    exit;
}

// Read JSON body, or fall back to form POST data
$raw = file_get_contents('php://input');
$data = json_decode($raw, true);
if (!is_array($data)) {
    $data = $_POST;
}

$username = trim((string)($data['username'] ?? ''));
$password = (string)($data['password'] ?? '');

// Match registerPage.java's 6-character minimum password rule
if ($username === '' || strlen($password) < 6) {
    http_response_code(400);
    echo json_encode(['ok' => false, 'error' => 'Username required and password must be at least 6 characters']);
    exit;
}

try {
    // Reject duplicate usernames
    $check = $pdo->prepare('SELECT id FROM users WHERE username = ? LIMIT 1');
    $check->execute([$username]);
    if ($check->fetch()) {
        http_response_code(409);
        echo json_encode(['ok' => false, 'error' => 'Username already exists']);
        exit;
    }

    // Store a salted password hash, never plain text
    $hash = password_hash($password, PASSWORD_DEFAULT);
    $stmt = $pdo->prepare('INSERT INTO users (username, password_hash) VALUES (?, ?)');
    $stmt->execute([$username, $hash]);

    http_response_code(201);
    echo json_encode([
        'ok' => true,
        'user_id' => (int)$pdo->lastInsertId(),
        'username' => $username,
    ]);
} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode(['ok' => false, 'error' => 'Server error']);
}