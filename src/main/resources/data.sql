INSERT INTO usuarios (id, nombre, matricula, correo, telefono, password, rol, ues, programa_estudios) VALUES
(1, 'Revisor General', NULL, 'revisor@umb.edu.mx', '0000000000', '1234', 'REVISOR', 'UMB', 'Titulación'),
(2, 'Juan Pérez López', '20230001', 'egresado@umb.edu.mx', '7220000000', '1234', 'EGRESADO', 'UES Ocoyoacac', 'Ingeniería en Sistemas');

INSERT INTO expedientes (id, id_egresado, opcion_titulacion, fecha_apertura, estado_general, observaciones_generales) VALUES
(1, 2, 'Tesis Profesional', CURDATE(), 'EN_PROCESO', NULL);

INSERT INTO documentos_requeridos (id, numero, nombre, descripcion, obligatorio, aplica_para_opcion) VALUES
(1, 1, 'Acta de nacimiento', 'Original actualizada certificada.', 1, 'TODAS'),
(2, 2, 'CURP', 'Formato actual.', 1, 'TODAS'),
(3, 3, 'Certificado de Bachillerato', 'Original. Si no trae periodo de inicio y término, anexar constancia y validación.', 1, 'TODAS'),
(4, 4, 'Certificado Total de Licenciatura', 'Firmado, original y con validación.', 1, 'TODAS'),
(5, 5, 'Carta de liberación de Servicio Social UMB', 'Original.', 1, 'TODAS'),
(6, 6, 'Fotografías título', '4 fotografías de título auto-adheribles. Para esta versión digital se sube evidencia en PDF.', 1, 'TODAS'),
(7, 7, 'Constancia de no adeudo', 'Original y sin abreviaturas en grados académicos.', 1, 'TODAS'),
(8, 8, 'Pago de derechos por trámite de titulación', 'Formato Universal de Pago y comprobante en copia.', 1, 'TODAS'),
(9, 9, 'Formato 1 Registro de opción de Titulación', 'Original. Aplica para registrar el método de titulación elegido.', 1, 'TODAS'),
(10, 10, 'Formato 2 Anteproyecto de Trabajo', 'Para todo trabajo escrito.', 1, 'TRABAJO_ESCRITO'),
(11, 11, 'Formato 3 Liberación de Trabajo Final', 'Original. Aplica cuando existe trabajo escrito final liberado.', 1, 'TRABAJO_ESCRITO'),
(12, 12, 'Formato 4', 'Original.', 1, 'TODAS'),
(13, 13, 'Formato 4 B', 'Documento complementario.', 1, 'TODAS'),
(14, 14, 'Carátula de Trabajo liberada con firmas', 'Para todo trabajo escrito.', 1, 'TRABAJO_ESCRITO'),
(15, 15, 'Formato 5 Asignación de Jurado', 'Documento de asignación de jurado.', 1, 'TODAS'),
(16, 16, 'Acta de Comité', 'Aplica en Tesis, Proyecto de Investigación, Posgrado y Experiencia Profesional.', 1, 'COMITE_ESPECIAL'),
(17, 17, 'Acta de Calificación de Seminario de Titulación', 'Aplica para la opción de Seminario de Titulación.', 1, 'SEMINARIO'),
(18, 18, 'Historial Académico', 'Solo en modalidad Promedio General Sobresaliente, con validación de coordinación.', 1, 'PROMEDIO'),
(19, 19, 'Acta de Comité de Titulación', 'Documento condicional: aplica cuando exceden 4 años y medio para el proceso de titulación.', 0, 'CONDICIONAL_TIEMPO'),
(20, 20, 'Testimonio de CENEVAL', 'Original. Aplica para EGEL/CENEVAL.', 1, 'CENEVAL'),
(21, 21, 'Copia de Acta de Recepción', 'Copia del acta de recepción.', 1, 'TODAS');
