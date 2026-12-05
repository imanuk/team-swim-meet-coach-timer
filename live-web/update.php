<?php
declare(strict_types=1);
// Receiver for the swim timer. Auth by key hash, whitelist every field, atomic writes.
header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');
header('X-Robots-Tag: noindex, nofollow');
register_shutdown_function(function () {
    $e = error_get_last();
    if ($e && in_array($e['type'], [E_ERROR, E_PARSE, E_CORE_ERROR, E_COMPILE_ERROR], true) && !headers_sent()) {
        http_response_code(500);
        echo json_encode(['ok' => false, 'error' => 'php: ' . $e['message']]);
    }
});
function out(int $c, array $b): void { http_response_code($c); echo json_encode($b); exit; }
if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'POST') out(405, ['ok' => false, 'error' => 'POST only']);
require __DIR__ . '/update-config.php';   // defines LIVE_KEY_SHA256 only
$given = $_SERVER['HTTP_X_LIVE_KEY'] ?? '';
if (!is_string($given) || $given === '' || !hash_equals(LIVE_KEY_SHA256, hash('sha256', $given))) { sleep(1); out(403, ['ok' => false, 'error' => 'wrong key']); }
$raw = file_get_contents('php://input', false, null, 0, 1024 * 1024 + 1);
if ($raw === false || strlen($raw) > 1024 * 1024) out(413, ['ok' => false, 'error' => 'body too large']);
$in = json_decode($raw, true);
if (!is_array($in)) out(400, ['ok' => false, 'error' => 'body is not JSON']);
$dir = __DIR__ . '/data';
if (!is_dir($dir) && !@mkdir($dir, 0755, true)) out(500, ['ok' => false, 'error' => 'cannot create data folder']);
function write_json(string $f, array $d): bool {
    $t = $f . '.' . bin2hex(random_bytes(4)) . '.tmp';
    if (file_put_contents($t, json_encode($d, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES), LOCK_EX) === false) return false;
    return rename($t, $f);
}
function num($v, int $min, int $max): ?int {
    if (!(is_int($v) || (is_float($v) && is_finite($v)))) return null;
    $i = (int) round($v);
    return ($i < $min || $i > $max) ? null : $i;
}
const MAXMS = 86400000;
function clean_str($v, int $max): string {
    if (!is_string($v)) return '';
    $v = preg_replace('/[\x00-\x1F\x7F]/', ' ', $v);
    $v = trim(preg_replace('/\s+/', ' ', (string) $v));
    $v = function_exists('mb_substr') ? mb_substr($v, 0, $max) : substr($v, 0, $max);
    while ($v !== '' && !preg_match('//u', $v)) $v = substr($v, 0, -1);   // never leave half a multibyte character
    return $v;
}
function clean_names($v): array {
    $out = [];
    if (!is_array($v)) return $out;
    foreach (array_slice(array_values($v), 0, 8) as $n) $out[] = clean_str($n, 40);
    return $out;
}
function clean_legs($legs): array {
    $out = [];
    if (!is_array($legs)) return $out;
    foreach (array_slice(array_values($legs), 0, 8) as $l) {
        if (!is_array($l) || count($l) < 2) continue;
        $s = num($l[0] ?? null, 0, MAXMS); $c = num($l[1] ?? null, 0, MAXMS);
        if ($s === null || $c === null) continue;
        $out[] = [$s, $c];
    }
    return $out;
}
$now = (int) round(microtime(true) * 1000);
switch ($in['action'] ?? '') {
    case 'ping':
        out(200, ['ok' => true, 'receivedAtMs' => $now, 'php' => PHP_VERSION, 'writable' => is_writable($dir)]);
    case 'wipe':
        if (!write_json("$dir/state.json", ['empty' => true, 'receivedAtMs' => $now])) out(500, ['ok' => false, 'error' => 'write failed']);
        out(200, ['ok' => true, 'receivedAtMs' => $now]);
    case 'state':
        $cur = is_array($in['current'] ?? null) ? $in['current'] : [];
        $status = in_array($cur['status'] ?? '', ['idle', 'racing', 'done'], true) ? $cur['status'] : 'idle';
        $ev = num($cur['ev'] ?? null, 1, 9999);
        $res = [];
        foreach (array_slice(is_array($in['results'] ?? null) ? array_values($in['results']) : [], 0, 400) as $r) {
            if (!is_array($r)) continue;
            $e = num($r['ev'] ?? null, 1, 9999); if ($e === null) continue;
            $res[] = ['ev' => $e, 'n' => clean_str($r['n'] ?? '', 100), 'sw' => clean_names($r['sw'] ?? []), 'final' => num($r['final'] ?? null, 0, MAXMS), 'legs' => clean_legs($r['legs'] ?? []), 'pos' => num($r['pos'] ?? null, 1, 8)];
        }
        $doc = [
            'seq' => num($in['seq'] ?? null, 0, 2000000000) ?? 0,
            'phoneNowMs' => num($in['phoneNowMs'] ?? null, 0, PHP_INT_MAX >> 1) ?? 0,
            'receivedAtMs' => $now,
            'current' => ['ev' => $ev ?? 1, 'n' => clean_str($cur['n'] ?? '', 100), 'sw' => clean_names($cur['sw'] ?? []), 'status' => $status, 'elapsedMs' => num($cur['elapsedMs'] ?? null, 0, MAXMS), 'legs' => clean_legs($cur['legs'] ?? []), 'pos' => num($cur['pos'] ?? null, 1, 8)],
            'results' => $res,
        ];
        if (!write_json("$dir/state.json", $doc)) out(500, ['ok' => false, 'error' => 'write failed']);
        out(200, ['ok' => true, 'receivedAtMs' => $now, 'seq' => $doc['seq']]);
    default:
        out(400, ['ok' => false, 'error' => 'unknown action']);
}
