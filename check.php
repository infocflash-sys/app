<?php
/**
 * check.php - Verifica si un cliente requiere firma digital
 * 
 * Guardar en: /home/intran23/archivoscompartidos.intranetflash.com/public/archivos/check.php
 * URL: https://archivoscompartidos.intranetflash.com/archivos/check.php
 * 
 * Métodos: GET (pruebas navegador) y POST (producción)
 * 
 * GET:  ?pieza_id=123
 * POST: {"pieza_id": 12345} + Header: Authorization: Bearer [token]
 * 
 * Respuesta JSON:
 *   {"codigo": 1, "mensaje": "ok", "requiere_firma": 1}
 *   {"codigo": 1, "mensaje": "ok", "requiere_firma": 0}
 *   {"codigo": 0, "mensaje": "error"}
 */

// --- Configuración de la base de datos ---
$host = "173.231.200.130";
$dbname = "intran23_mis_envios";
$username = "intran23_Alvaro";
$password = "Alvaro1324";

// --- Cabeceras ---
header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization');

// Manejar preflight CORS
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

// --- Leer pieza_id según método ---
$pieza_id = 0;

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    // Para pruebas desde navegador: https://.../check.php?pieza_id=123
    $pieza_id = isset($_GET['pieza_id']) ? intval($_GET['pieza_id']) : 0;
    if ($pieza_id <= 0) {
        echo json_encode(["codigo" => 0, "mensaje" => "Usá ?pieza_id=123 en la URL"]);
        exit();
    }
} elseif ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // Para producción desde la app Android
    // Autenticación (Bearer token) - opcional en esta ubicación
    $authHeader = null;
    if (isset($_SERVER['HTTP_AUTHORIZATION'])) {
        $authHeader = $_SERVER['HTTP_AUTHORIZATION'];
    } elseif (function_exists('apache_request_headers')) {
        $headers = apache_request_headers();
        if (isset($headers['Authorization'])) {
            $authHeader = $headers['Authorization'];
        }
    }

    $input = json_decode(file_get_contents('php://input'), true);
    if (!$input || !isset($input['pieza_id'])) {
        http_response_code(400);
        echo json_encode(["codigo" => 0, "mensaje" => "pieza_id es requerido"]);
        exit();
    }
    $pieza_id = intval($input['pieza_id']);
} else {
    http_response_code(405);
    echo json_encode(["codigo" => 0, "mensaje" => "Método no permitido"]);
    exit();
}

if ($pieza_id <= 0) {
    http_response_code(400);
    echo json_encode(["codigo" => 0, "mensaje" => "pieza_id inválido"]);
    exit();
}

// --- Conectar a la base de datos ---
try {
    $pdo = new PDO("mysql:host=$host;dbname=$dbname;charset=utf8", $username, $password);
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode(["codigo" => 0, "mensaje" => "Error de conexión a la base de datos"]);
    exit();
}

try {
    // --- Consulta: pieza_id -> comprobante_id -> cliente_id -> firma ---
    $sql = "
        SELECT c.firma
        FROM flash_piezas p
        INNER JOIN flash_comprobantes_ingresos ci ON p.comprobante_id = ci.id
        INNER JOIN flash_clientes c ON ci.cliente_id = c.id
        WHERE p.id = :pieza_id
        LIMIT 1
    ";

    $stmt = $pdo->prepare($sql);
    $stmt->bindParam(':pieza_id', $pieza_id, PDO::PARAM_INT);
    $stmt->execute();

    $resultado = $stmt->fetch(PDO::FETCH_ASSOC);

    if ($resultado) {
        $requiere_firma = intval($resultado['firma']);
        echo json_encode([
            "codigo" => 1,
            "mensaje" => "ok",
            "requiere_firma" => $requiere_firma
        ]);
    } else {
        // No se encontró la pieza o no tiene cliente asociado
        echo json_encode([
            "codigo" => 1,
            "mensaje" => "ok",
            "requiere_firma" => 0
        ]);
    }

} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode(["codigo" => 0, "mensaje" => "Error al ejecutar la consulta"]);
}