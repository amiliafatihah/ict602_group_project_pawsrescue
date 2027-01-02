<?php
// api.php
header('Content-Type: application/json; charset=utf-8');

try {
    require_once 'config.php';
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode(['error' => 'Database connection failed']);
    exit;
}

$allowedCategories = ['Needs Help', 'Feeding Spot', 'Up for Adoption'];
$method = $_SERVER['REQUEST_METHOD'];

try {
    if ($method === 'GET') {
        $stmt = $pdo->query(
            "SELECT *
             FROM pet_reports
             ORDER BY report_date DESC"
        );
        $reports = $stmt->fetchAll(PDO::FETCH_ASSOC);
        echo json_encode($reports, JSON_PRETTY_PRINT);
        exit;
    }

    if ($method === 'POST') {
        $raw = file_get_contents('php://input');
        $input = json_decode($raw, true);
        if (!is_array($input)) {
            $input = $_POST;
        }

        $username = trim((string)($input['username'] ?? ''));
        $category = trim((string)($input['category'] ?? ''));
        $description = trim((string)($input['description'] ?? ''));
        $latitude = $input['latitude'] ?? null;
        $longitude = $input['longitude'] ?? null;
        $userAgent = trim((string)($input['user_agent'] ?? $input['device_info'] ?? ($_SERVER['HTTP_USER_AGENT'] ?? 'Unknown')));

        if ($username === '' || $description === '' || !in_array($category, $allowedCategories, true)) {
            http_response_code(400);
            echo json_encode(['error' => 'Invalid username, description, or category']);
            exit;
        }

        if (!is_numeric($latitude) || !is_numeric($longitude) || abs((float)$latitude) > 90 || abs((float)$longitude) > 180) {
            http_response_code(400);
            echo json_encode(['error' => 'Invalid latitude or longitude']);
            exit;
        }

        $stmt = $pdo->prepare(
            "INSERT INTO pet_reports (username, category, description, latitude, longitude, user_agent, report_date)
             VALUES (?, ?, ?, ?, ?, ?, ?)"
        );
        $stmt->execute([
            $username,
            $category,
            $description,
            (float)$latitude,
            (float)$longitude,
            substr($userAgent, 0, 255),
            date('Y-m-d H:i:s'),
        ]);

        http_response_code(201);
        echo json_encode([
            'status' => 'ok',
            'id' => (int)$pdo->lastInsertId(),
        ]);
        exit;
    }

    http_response_code(405);
    echo json_encode(['error' => 'Method not allowed']);
} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode(['error' => 'Server error']);
}
