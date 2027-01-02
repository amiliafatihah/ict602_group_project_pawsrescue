<?php
require_once 'config.php';

// --- Allowed categories (strictly matching assignment rubric) ---
$types = [
    'needs-help'   => 'Needs Help',
    'feeding-spot' => 'Feeding Spot',
    'adoption'     => 'Up for Adoption',
];

// --- Logic 1: Handle Form Submission ---
$error = '';
$old = [
    'category'    => 'needs-help',
    'description' => '',
    'latitude'    => '',
    'longitude'   => '',
    'username'    => '',
];

if ($_SERVER['REQUEST_METHOD'] === 'POST' && isset($_POST['submit_report'])) {
    foreach ($old as $field => $default) {
        $value = $_POST[$field] ?? '';
        $old[$field] = is_string($value) ? trim($value) : '';
    }

    $lat = $old['latitude'];
    $lng = $old['longitude'];
    $userAgent = substr((string)($_SERVER['HTTP_USER_AGENT'] ?? 'Unknown'), 0, 255);

    if (!isset($types[$old['category']])) {
        $error = 'Please choose a valid category.';
    } elseif ($old['description'] === '' || $old['username'] === '') {
        $error = 'Fill in the description and your username.';
    } elseif (!is_numeric($lat) || !is_numeric($lng) || abs((float)$lat) > 90 || abs((float)$lng) > 180) {
        $error = 'Enter a latitude from -90 to 90 and a longitude from -180 to 180.';
    } else {
        $categoryLabel = $types[$old['category']];
        $stmt = $pdo->prepare(
            "INSERT INTO pet_reports (username, category, description, latitude, longitude, user_agent, report_date)
             VALUES (?, ?, ?, ?, ?, ?, ?)"
        );
        $stmt->execute([
            $old['username'],
            $categoryLabel,
            $old['description'],
            (float)$lat,
            (float)$lng,
            $userAgent,
            date('Y-m-d H:i:s'),
        ]);

        header("Location: index.php?sent=1");
        exit;
    }
}

// --- Logic 2: Fetch All Reports for Table & Map ---
$stmt = $pdo->query("SELECT * FROM pet_reports ORDER BY report_date DESC");
$all_reports = $stmt->fetchAll(PDO::FETCH_ASSOC);

function e($value)
{
    return htmlspecialchars((string)$value, ENT_QUOTES, 'UTF-8');
}

function short_user_agent($ua)
{
    $ua = (string)$ua;
    if ($ua === '') {
        return 'Unknown';
    }
    if (stripos($ua, 'Android') !== false) {
        return 'Android app / browser';
    }
    if (stripos($ua, 'iPhone') !== false || stripos($ua, 'iPad') !== false) {
        return 'iOS device';
    }
    if (stripos($ua, 'Windows') !== false) {
        return 'Windows browser';
    }
    if (stripos($ua, 'Macintosh') !== false || stripos($ua, 'Mac OS') !== false) {
        return 'macOS browser';
    }
    if (function_exists('mb_strimwidth')) {
        return mb_strimwidth($ua, 0, 32, '...');
    }
    return strlen($ua) > 32 ? substr($ua, 0, 29) . '...' : $ua;
}

function category_key($category, $types)
{
    foreach ($types as $key => $label) {
        if ($category === $label || $category === $key) {
            return $key;
        }
    }
    return 'needs-help';
}

$counts = array_fill_keys(array_keys($types), 0);
$map_points = [];
foreach ($all_reports as $row) {
    $key = category_key($row['category'] ?? '', $types);
    $label = $types[$key];
    $counts[$key]++;
    $map_points[] = [
        'lat'  => (float)$row['latitude'],
        'lng'  => (float)$row['longitude'],
        'type' => $key,
        'name' => $label . ' — ' . ($row['description'] ?? '') . ' (' . ($row['username'] ?? '') . ')',
    ];
}
?>
<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Paw Report</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link
        href="https://fonts.googleapis.com/css2?family=Fredoka:wght@500;600;700&family=Nunito:wght@400;600;700;800&display=swap"
        rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css" rel="stylesheet">
    <style>
        :root {
            --sign: #ffd666;
            --asphalt: #4a2c4f;
            --concrete: #fff0f6;
            --paper: #ffffff;
            --muted: #7b6180;
            --pink: #ffc4da;
            --needs-help: #c4352c;
            --feeding-spot: #12795f;
            --adoption: #6b51c4;
        }

        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            background: var(--concrete);
            color: var(--asphalt);
            font: 600 16px/1.5 Nunito, "Segoe UI", system-ui, sans-serif;
        }

        .wrap {
            max-width: 1240px;
            margin: 0 auto;
            padding-inline: 24px;
        }

        header {
            background: var(--sign);
            padding: 40px 0 120px;
            position: relative;
        }

        h1 {
            margin: 0;
            font-size: clamp(2.4rem, 6.5vw, 5rem);
            font-weight: 900;
            line-height: .98;
            letter-spacing: -.02em;
        }

        header p {
            margin: 14px 0 0;
            font-size: 1.15rem;
            font-weight: 600;
            max-width: 46ch;
        }

        .console {
            display: grid;
            grid-template-columns: 1.45fr 1fr;
            margin-top: -76px;
            position: relative;
            background: var(--paper);
            border: 4px solid var(--asphalt);
            border-radius: 22px;
            overflow: hidden;
            box-shadow: 0 30px 60px -30px rgba(32, 40, 45, .6);
        }

        .map-pane {
            position: relative;
            min-height: 520px;
            background: #d5dcd9;
            isolation: isolate;
        }

        #map {
            position: absolute;
            inset: 0;
        }

        .map-hint {
            position: absolute;
            z-index: 1000;
            left: 16px;
            right: 16px;
            bottom: 26px;
            width: fit-content;
            margin: 0 auto;
            padding: 8px 18px;
            border-radius: 40px;
            background: var(--asphalt);
            color: #fff;
            font-weight: 600;
            text-align: center;
            pointer-events: none;
        }

        form {
            padding: 28px;
        }

        h2 {
            margin: 0 0 18px;
            font-size: 1.7rem;
            font-weight: 900;
            line-height: 1.15;
        }

        label,
        legend {
            display: block;
            font-weight: 800;
            font-size: .95rem;
            margin-bottom: 5px;
        }

        input[type=text],
        input[type=number],
        input[type=search],
        textarea {
            width: 100%;
            padding: 11px 13px;
            font: inherit;
            color: inherit;
            background: #f4f6f5;
            border: 2px solid #c3cbc7;
            border-radius: 10px;
        }

        textarea {
            min-height: 84px;
            resize: vertical;
        }

        input:focus,
        textarea:focus {
            background: #fff;
            border-color: var(--asphalt);
        }

        :focus-visible {
            outline: 3px solid var(--adoption);
            outline-offset: 2px;
        }

        .field {
            margin-bottom: 16px;
        }

        .pair {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 12px;
        }

        fieldset {
            border: 0;
            padding: 0;
            margin: 0 0 16px;
        }

        .choices {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 8px;
        }

        .choices label {
            position: relative;
            margin: 0;
            text-align: center;
            cursor: pointer;
            font-weight: 600;
            font-size: .85rem;
            line-height: 1.2;
        }

        .choices input {
            position: absolute;
            opacity: 0;
            width: 1px;
            height: 1px;
        }

        .bubble {
            display: grid;
            place-items: center;
            width: 46px;
            height: 46px;
            margin: 12px auto 16px;
            transform: rotate(45deg);
            border-radius: 8px;
            background: #dfe4e2;
            border: 3px solid var(--asphalt);
            transition: transform .18s, background .18s;
        }

        .bubble svg {
            width: 30px;
            height: 30px;
            transform: rotate(-45deg);
            fill: none;
            stroke: var(--asphalt);
            stroke-width: 2.2;
            stroke-linecap: round;
            stroke-linejoin: round;
        }

        .choices input:checked+.bubble {
            background: var(--sign);
            transform: rotate(45deg) scale(1.18);
        }

        .choices input:checked~span:last-child {
            font-weight: 900;
        }

        button {
            font: inherit;
            cursor: pointer;
        }

        .locate {
            background: none;
            border: 0;
            padding: 0;
            margin: -6px 0 16px;
            font-weight: 800;
            color: var(--adoption);
            text-decoration: underline;
        }

        .submit {
            width: 100%;
            padding: 15px;
            font-weight: 900;
            font-size: 1.15rem;
            background: var(--asphalt);
            color: var(--sign);
            border: 0;
            border-radius: 12px;
        }

        .submit:hover {
            background: #000;
        }

        .reports {
            padding-top: 56px;
            padding-bottom: 64px;
        }

        .reports-head {
            display: flex;
            flex-wrap: wrap;
            gap: 14px;
            align-items: center;
            justify-content: space-between;
        }

        .reports-head h2 {
            margin: 0;
        }

        .api {
            color: inherit;
            font-weight: 800;
        }

        .toolbar {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            margin: 18px 0;
        }

        .chip {
            padding: 7px 16px;
            font-weight: 800;
            background: var(--paper);
            border: 2px solid var(--asphalt);
            border-radius: 40px;
        }

        .chip[aria-pressed=true] {
            background: var(--asphalt);
            color: #fff;
        }

        .toolbar input {
            flex: 1 1 220px;
            margin-left: auto;
            max-width: 320px;
            background: var(--paper);
            border-radius: 40px;
        }

        table {
            width: 100%;
            border-collapse: separate;
            border-spacing: 0 8px;
        }

        th {
            text-align: left;
            font-size: .9rem;
            color: var(--muted);
            padding: 0 16px;
        }

        td {
            background: var(--paper);
            padding: 14px 16px;
            vertical-align: middle;
            overflow-wrap: anywhere;
        }

        td:first-child {
            border-left: 10px solid var(--c);
            border-radius: 12px 0 0 12px;
        }

        td:last-child {
            border-radius: 0 12px 12px 0;
        }

        tr.needs-help {
            --c: var(--needs-help);
        }

        tr.feeding-spot {
            --c: var(--feeding-spot);
        }

        tr.adoption {
            --c: var(--adoption);
        }

        .type {
            color: var(--c);
            font-weight: 800;
            white-space: nowrap;
        }

        time small {
            display: block;
            color: var(--muted);
            font-size: .78rem;
        }

        .coords {
            background: none;
            border: 0;
            padding: 0;
            color: inherit;
            text-decoration: underline dotted;
            text-underline-offset: 3px;
            font-variant-numeric: tabular-nums;
            text-align: left;
        }

        .ua {
            font-size: .85rem;
            color: var(--muted);
            white-space: nowrap;
        }

        .empty {
            padding: 32px;
            text-align: center;
            font-weight: 600;
            background: var(--paper);
            border-radius: 12px;
        }

        .pin {
            width: 26px;
            height: 26px;
            transform: rotate(45deg);
            border: 3px solid #fff;
            border-radius: 5px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, .45);
        }

        .pin.draft {
            background: var(--sign);
            border-color: var(--asphalt);
            animation: drop .4s ease-out;
        }

        @keyframes drop {
            from {
                translate: 0 -30px;
                opacity: 0;
            }
        }

        @media (max-width: 900px) {
            .console {
                grid-template-columns: 1fr;
            }

            .map-pane {
                min-height: 340px;
            }
        }

        @media (max-width: 640px) {
            .wrap {
                padding-inline: 14px;
            }

            form {
                padding: 20px 16px;
            }

            thead {
                display: none;
            }

            table,
            tbody,
            tr,
            td {
                display: block;
            }

            tr {
                margin-bottom: 12px;
                background: var(--paper);
                border-left: 10px solid var(--c);
                border-radius: 12px;
                padding: 10px 0;
            }

            td,
            td:first-child,
            td:last-child {
                border: 0;
                border-radius: 0;
                padding: 3px 14px;
            }

            .toolbar input {
                max-width: none;
            }
        }

        /* Cute theme */
        body {
            background: var(--concrete) url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='120' height='120' fill='%23ffd3e4'%3E%3Cg transform='translate(20 20) rotate(-20)'%3E%3Cellipse cx='12' cy='16' rx='6' ry='5'/%3E%3Ccircle cx='3' cy='10' r='2.5'/%3E%3Ccircle cx='8' cy='4' r='2.5'/%3E%3Ccircle cx='16' cy='4' r='2.5'/%3E%3Ccircle cx='21' cy='10' r='2.5'/%3E%3C/g%3E%3C/svg%3E");
        }

        h1,
        h2,
        .submit {
            font-family: Fredoka, Nunito, system-ui, sans-serif;
            font-weight: 700;
            letter-spacing: 0;
        }

        header {
            background: var(--pink);
            text-align: center;
            padding-bottom: 130px;
            border-radius: 0 0 50% 50% / 0 0 56px 56px;
        }

        header p {
            margin-inline: auto;
        }

        .pets {
            display: flex;
            justify-content: center;
            gap: 24px;
            margin-top: -92px;
            position: relative;
        }

        .pets svg {
            width: 120px;
            height: 92px;
            display: block;
        }

        .console {
            margin-top: 0;
            border: 4px solid #fff;
            border-radius: 36px;
            box-shadow: 0 18px 40px -20px rgba(201, 47, 107, .45);
        }

        input[type=text],
        input[type=number],
        input[type=search],
        textarea {
            background: #fff8fb;
            border-color: var(--pink);
            border-radius: 24px;
            padding-inline: 18px;
        }

        .bubble,
        .choices input:checked+.bubble {
            transform: none;
            border-radius: 50%;
            width: 58px;
            height: 58px;
            margin: 6px auto 8px;
            border: 3px solid var(--pink);
            background: #fff;
        }

        .bubble svg {
            transform: none;
        }

        .choices input:checked+.bubble {
            background: var(--sign);
            border-color: var(--asphalt);
            transform: scale(1.1);
        }

        .submit {
            background: #c92f6b;
            color: #fff;
            border-radius: 40px;
            box-shadow: 0 5px 0 #8f1f4b;
        }

        .chip {
            border-color: var(--pink);
        }

        .chip[aria-pressed=true] {
            border-color: var(--asphalt);
        }

        td:first-child {
            border-radius: 24px 0 0 24px;
        }

        td:last-child {
            border-radius: 0 24px 24px 0;
        }

        .empty {
            border-radius: 24px;
        }

        .pin,
        .pin.draft {
            border-radius: 50% 50% 4px 50%;
        }

        .pair {
            align-items: end;
        }

        .notice {
            margin: 0 0 16px;
            padding: 10px 16px;
            border-radius: 16px;
        }

        .notice.good {
            background: #dcf5ec;
            color: #0d5c48;
        }

        .notice.bad {
            background: #ffe3e1;
            color: #9c2a23;
        }

        [hidden] {
            display: none !important;
        }
    </style>
</head>

<body>
    <header>
        <div class="wrap">
            <h1>Paw Report</h1>
            <p>Spot a stray animal? Drop a paw print on the map so rescuers, feeders, and adopters can help.</p>
        </div>
    </header>

    <main>
        <div class="wrap">
            <div class="pets" aria-hidden="true">
                <svg viewBox="0 0 120 92">
                    <path fill="#ffb865" d="M18 92V42L22 8L46 24Q60 20 74 24L98 8L102 42V92Z" />
                    <path fill="#ff8fb3" d="M27 19l13 10l-15 8zM93 19L80 29l15 8z" />
                    <g fill="#4a2c4f">
                        <circle cx="42" cy="54" r="5" />
                        <circle cx="78" cy="54" r="5" />
                        <path d="M55 64h10l-5 6z" />
                    </g>
                    <path fill="none" stroke="#4a2c4f" stroke-width="2.5" stroke-linecap="round"
                        d="M50 74q5 5 10-2q5 7 10 2M30 66l-22-3M30 73l-20 5M90 66l22-3M90 73l20 5" />
                </svg>
                <svg viewBox="0 0 120 92">
                    <path fill="#fff" d="M20 92V46Q20 14 60 14T100 46V92Z" />
                    <path fill="#a9714b" d="M30 18Q4 14 6 56q8 14 22 0zM90 18q26-4 24 38q-8 14-22 0z" />
                    <g fill="#4a2c4f">
                        <circle cx="43" cy="48" r="5" />
                        <circle cx="77" cy="48" r="5" />
                        <ellipse cx="60" cy="63" rx="9" ry="6" />
                    </g>
                    <path fill="#ff8fb3" d="M53 76h14q0 16-7 16t-7-16z" />
                    <path fill="none" stroke="#4a2c4f" stroke-width="2.5" stroke-linecap="round"
                        d="M48 74q6 6 12-4q6 10 12 4" />
                </svg>
            </div>
            <div class="console">
                <div class="map-pane">
                    <div id="map" role="region" aria-label="Map of pet reports"></div>
                    <div class="map-hint" id="hint">Tap the map where you saw the animal</div>
                </div>

                <form method="POST" action="index.php">
                    <h2>Tell us about them</h2>

                    <?php if ($error): ?>
                        <p class="notice bad" role="alert"><?= e($error) ?></p>
                    <?php elseif (isset($_GET['sent'])): ?>
                        <p class="notice good" role="status">Report sent. Thank you for helping!</p>
                    <?php endif; ?>

                    <fieldset>
                        <legend>Category</legend>
                        <div class="choices">
                            <?php
                            $icons = [
                                'needs-help'   => '<path d="M9 4h6v5h5v6h-5v5H9v-5H4V9h5z"/>',
                                'feeding-spot' => '<path d="M3 11l9-7l9 7M6 10v10h12V10M12 17l-2.500-2.500a1.700 1.700 0 0 1 2.500-2.300a1.700 1.700 0 0 1 2.500 2.300z"/>',
                                'adoption'     => '<circle cx="12" cy="12" r="7"/><path d="M12 9v6M9 12h6"/>',
                            ];
                            foreach ($types as $key => $label): ?>
                                <label>
                                    <input type="radio" name="category" value="<?= e($key) ?>" <?= $old['category'] === $key ? 'checked' : '' ?>>
                                    <span class="bubble" aria-hidden="true"><svg viewBox="0 0 24 24"><?= $icons[$key] ?></svg></span>
                                    <span><?= e($label) ?></span>
                                </label>
                            <?php endforeach; ?>
                        </div>
                    </fieldset>

                    <div class="field">
                        <label for="username">Your username</label>
                        <input type="text" id="username" name="username" maxlength="100" value="<?= e($old['username']) ?>" required>
                    </div>

                    <div class="field">
                        <label for="description">Description</label>
                        <textarea id="description" name="description" required placeholder="Animal type, color, condition, contact..."><?= e($old['description']) ?></textarea>
                    </div>

                    <div class="field pair">
                        <div>
                            <label for="latitude">Latitude</label>
                            <input type="number" step="any" min="-90" max="90" id="latitude" name="latitude" value="<?= e($old['latitude']) ?>" required>
                        </div>
                        <div>
                            <label for="longitude">Longitude</label>
                            <input type="number" step="any" min="-180" max="180" id="longitude" name="longitude" value="<?= e($old['longitude']) ?>" required>
                        </div>
                    </div>
                    <button type="button" class="locate" id="locate">Use my current location</button>

                    <button type="submit" name="submit_report" class="submit">Send report</button>
                </form>
            </div>
        </div>

        <section class="wrap reports">
            <div class="reports-head">
                <h2>Pet reports</h2>
                <a class="api" href="api.php" target="_blank" rel="noopener">View JSON API</a>
            </div>

            <div class="toolbar">
                <button type="button" class="chip" data-filter="all" aria-pressed="true">All <?= count($all_reports) ?></button>
                <?php foreach ($types as $key => $label): ?>
                    <button type="button" class="chip" data-filter="<?= e($key) ?>" aria-pressed="false"><?= e($label) ?> <?= $counts[$key] ?></button>
                <?php endforeach; ?>
                <input type="search" id="search" placeholder="Search username, description or device" aria-label="Search username, description or device">
            </div>

            <?php if ($all_reports): ?>
                <table>
                    <thead>
                        <tr>
                            <th>Category</th>
                            <th>Username</th>
                            <th>Description</th>
                            <th>Date (ISO)</th>
                            <th>Coordinates</th>
                            <th>Device</th>
                        </tr>
                    </thead>
                    <tbody>
                        <?php foreach ($all_reports as $row):
                            $key = category_key($row['category'] ?? '', $types);
                            $time = strtotime($row['report_date']); ?>
                            <tr class="<?= e($key) ?>" data-type="<?= e($key) ?>"
                                data-text="<?= e(($types[$key] ?? '') . ' ' . ($row['username'] ?? '') . ' ' . ($row['description'] ?? '') . ' ' . ($row['user_agent'] ?? '')) ?>">
                                <td class="type"><?= e($types[$key]) ?></td>
                                <td><?= e($row['username'] ?? '') ?></td>
                                <td><?= e($row['description'] ?? '') ?></td>
                                <td>
                                    <time datetime="<?= date('c', $time) ?>"><?= date('j M Y, g:i a', $time) ?><small><?= date('c', $time) ?></small></time>
                                </td>
                                <td>
                                    <button type="button" class="coords" title="Show on map"
                                        data-lat="<?= (float)$row['latitude'] ?>"
                                        data-lng="<?= (float)$row['longitude'] ?>"><?= (float)$row['latitude'] ?>, <?= (float)$row['longitude'] ?></button>
                                </td>
                                <td class="ua" title="<?= e($row['user_agent'] ?? '') ?>"><?= e(short_user_agent($row['user_agent'] ?? '')) ?></td>
                            </tr>
                        <?php endforeach; ?>
                    </tbody>
                </table>
            <?php endif; ?>

            <div class="empty" id="empty" <?= $all_reports ? 'hidden' : '' ?>>
                <?= $all_reports ? 'No reports match. Try another category or search.' : 'No reports yet. Add the first one with the form above.' ?>
            </div>
        </section>
    </main>

    <script src="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js"></script>
    <script>
        const points = <?= json_encode($map_points, JSON_HEX_TAG | JSON_HEX_AMP | JSON_HEX_APOS | JSON_HEX_QUOT | JSON_INVALID_UTF8_SUBSTITUTE) ?: '[]' ?>;
        const $ = (selector) => document.querySelector(selector);
        const latInput = $('#latitude'), lngInput = $('#longitude'), hint = $('#hint');
        let map, draft, filter = 'all';
        const markers = [];

        const icon = (type) => L.divIcon({
            className: '',
            html: `<div class="pin ${type === 'draft' ? 'draft' : ''}" style="background-color:var(--${type === 'draft' ? 'sign' : type})"></div>`,
            iconSize: [26, 26],
            iconAnchor: [13, 13]
        });

        function placeDraft(pan) {
            if (!map || latInput.value === '' || lngInput.value === '') return;
            const position = [+latInput.value, +lngInput.value];
            if (Math.abs(position[0]) > 90 || Math.abs(position[1]) > 180) return;
            if (draft) draft.setLatLng(position);
            else draft = L.marker(position, { icon: icon('draft'), zIndexOffset: 1000 }).addTo(map);
            hint.textContent = 'Location set. Tap again to move it.';
            if (pan) map.setView(position, Math.max(map.getZoom(), 14));
        }

        function setPosition(lat, lng, pan) {
            latInput.value = lat.toFixed(6);
            lngInput.value = lng.toFixed(6);
            placeDraft(pan);
        }

        if (window.L) {
            map = L.map('map', { scrollWheelZoom: false }).setView([6.42, 100.28], 10);
            L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
                maxZoom: 19,
                attribution: '&copy; OpenStreetMap contributors'
            }).addTo(map);

            points.forEach((p) => {
                const popup = document.createElement('strong');
                popup.textContent = p.name;
                markers.push({ type: p.type, layer: L.marker([p.lat, p.lng], { icon: icon(p.type), title: p.name }).bindPopup(popup).addTo(map) });
            });
            if (points.length) map.fitBounds(points.map((p) => [p.lat, p.lng]), { padding: [50, 50], maxZoom: 13 });

            map.on('click', (event) => {
                const at = event.latlng.wrap();
                setPosition(at.lat, at.lng, false);
            });
        } else {
            hint.textContent = 'Map unavailable. Type the coordinates instead.';
        }

        [latInput, lngInput].forEach((input) => input.addEventListener('change', () => placeDraft(true)));

        $('#locate').addEventListener('click', (event) => {
            const button = event.currentTarget;
            const fail = () => button.textContent = "Couldn't get your location. Tap the map or type it in.";
            if (!navigator.geolocation) return fail();
            button.textContent = 'Finding your location…';
            navigator.geolocation.getCurrentPosition((position) => {
                setPosition(position.coords.latitude, position.coords.longitude, true);
                button.textContent = 'Use my current location';
            }, fail, { enableHighAccuracy: true, timeout: 10000 });
        });

        function applyFilter() {
            const query = $('#search').value.trim().toLowerCase();
            let shown = 0;
            document.querySelectorAll('tbody tr').forEach((row) => {
                const match = (filter === 'all' || row.dataset.type === filter) && row.dataset.text.toLowerCase().includes(query);
                row.hidden = !match;
                if (match) shown++;
            });
            if ($('table')) {
                $('table').hidden = shown === 0;
                $('#empty').hidden = shown > 0;
            }
            markers.forEach((m) => (filter === 'all' || m.type === filter) ? m.layer.addTo(map) : m.layer.remove());
        }

        document.querySelectorAll('.chip').forEach((chip) => chip.addEventListener('click', () => {
            filter = chip.dataset.filter;
            document.querySelectorAll('.chip').forEach((c) => c.setAttribute('aria-pressed', c === chip));
            applyFilter();
        }));
        $('#search').addEventListener('input', applyFilter);

        document.querySelectorAll('.coords').forEach((button) => button.addEventListener('click', () => {
            if (!map) return;
            map.setView([+button.dataset.lat, +button.dataset.lng], 15);
            $('.console').scrollIntoView({ behavior: 'smooth' });
        }));
    </script>
</body>

</html>