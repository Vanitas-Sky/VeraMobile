package com.vera.mobile.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vera.mobile.data.remote.ApiService
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun TermsAcceptanceModal(
    token: String,
    apiService: ApiService,
    baseUrl: String = "https://vera.sarl",
    onAccepted: () -> Unit,
    onDeclined: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isSubmitting by remember { mutableStateOf(false) }
    var checkedState by remember { mutableStateOf(false) }

    // Control de pantallas de lectura interna
    var viewingDocument by remember { mutableStateOf<String?>(null) } // "terms" o "privacy"

    Dialog(
        onDismissRequest = { /* Modal obligatorio */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF1E293B),
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Términos Legales y Privacidad",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "Para continuar utilizando Vera Pocket en tu dispositivo, es necesario revisar y autorizar nuestros Términos de Servicio y el Aviso de Privacidad Integral bajo la normativa mexicana (LFPDPPP).",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8),
                    lineHeight = 18.sp
                )

                // Botones que abren las pantallas internas de lectura
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = { viewingDocument = "terms" },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Ver Términos", color = Color(0xFF38BDF8), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    TextButton(
                        onClick = { viewingDocument = "privacy" },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Ver Aviso de Privacidad", color = Color(0xFF38BDF8), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Checkbox de aceptación explícita
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = checkedState,
                        onCheckedChange = { checkedState = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFF10B981),
                            uncheckedColor = Color(0xFF64748B)
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "He leído y acepto los Términos de Servicio y el Aviso de Privacidad.",
                        fontSize = 11.sp,
                        color = Color.White
                    )
                }

                // Botones de acción inferior
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDeclined,
                        enabled = !isSubmitting
                    ) {
                        Text("Rechazar y Salir", color = Color(0xFFF87171), fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (checkedState) {
                                isSubmitting = true
                                coroutineScope.launch {
                                    try {
                                        val bearerHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
                                        val res = apiService.acceptTerms(bearerHeader)

                                        if (res.isSuccessful && res.body()?.success == true) {
                                            Toast.makeText(context, "Consentimiento guardado", Toast.LENGTH_SHORT).show()
                                            onAccepted()
                                        } else {
                                            val errStr = res.errorBody()?.string()
                                            val msg = try {
                                                JSONObject(errStr ?: "").getString("message")
                                            } catch (e: Exception) {
                                                "Error ${res.code()}: No autorizado"
                                            }
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Error de conexión con el servidor", Toast.LENGTH_SHORT).show()
                                    } finally {
                                        isSubmitting = false
                                    }
                                }
                            }
                        },
                        enabled = checkedState && !isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981),
                            disabledContainerColor = Color(0xFF334155)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Aceptar", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Modal de lectura nativa de Términos
    if (viewingDocument == "terms") {
        LegalViewerDialog(
            title = "Términos y Condiciones de Servicio",
            content = """
                TÉRMINOS Y CONDICIONES DE SERVICIO
                Vera ERP & Vera Pocket · Software de Gestión Financiera y Fiscal para PyMEs
                Versión 1.1 — Actualizado a Noviembre 2026

                1. IDENTIDAD DEL PROVEEDOR Y ACEPTACIÓN ELECTRÓNICA
                El presente contrato regula el acceso y uso de la plataforma tecnológica Vera ERP (accesible vía web en https://vera.sarl) y su aplicación móvil complementaria Vera Pocket (en adelante, conjuntamente "el Software").

                Al registrar una cuenta corporativa, iniciar sesión y marcar la casilla electrónica de aceptación, el Usuario y la persona física o moral que representa (en adelante, "el Cliente") manifiestan su consentimiento expreso con estos Términos, otorgando plena validez jurídica conforme al artículo 89 bis del Código de Comercio vigente en los Estados Unidos Mexicanos.

                2. NATURALEZA Y ALCANCE DE LA LICENCIA DE USO
                El Proveedor otorga al Cliente una Licencia de Uso de Software Propietario/Comercial bajo modalidad SaaS (Software as a Service), de carácter limitado, no exclusivo, intransferible, revocable y temporal durante la vigencia del servicio activo, exclusivamente para la gestión administrativa, contable y fiscal interna del Cliente.

                La titularidad de los derechos patrimoniales y morales sobre el código fuente, arquitectura, interfaces, logotipos, modelos de procesamiento y documentación del Software pertenece en exclusiva al Proveedor conforme a la Ley Federal del Derecho de Autor.

                Restricciones de uso: Queda estrictamente prohibido copiar, modificar, descompilar, aplicar ingeniería inversa, sublicenciar, revender el acceso o utilizar automatizaciones no autorizadas sobre los servicios web y móviles de la plataforma.

                3. EXCLUSIÓN DE RESPONSABILIDAD POR DIAGNÓSTICOS DE IA (VERA AI)
                El módulo asistente impulsado por Inteligencia Artificial ("Vera AI") genera análisis financieros preliminares, indicadores de liquidez, detección de comprobantes pendientes de complemento de pago y alertas contables con fines exclusivamente informativos y de apoyo operativo.

                Vera AI no constituye asesoría contable, fiscal ni legal vinculante, ni sustituye el criterio profesional de un Contador Público Certificado. El Cliente es el único responsable de la veracidad de los comprobantes cargados, así como de la revisión final y presentación oportuna de sus declaraciones y obligaciones tributarias ante el Servicio de Administración Tributaria (SAT).

                4. TITULARIDAD, CUSTODIA Y CONFIDENCIALIDAD DE LOS DATOS (LFPDPPP)
                El Cliente conserva en todo momento la propiedad y titularidad exclusiva de los Comprobantes Fiscales Digitales por Internet (CFDI XML/PDF), expedientes laborales, registros de nómina y movimientos financieros ingresados en la plataforma, manteniendo la facultad de exportarlos en formatos estructurados.

                Respecto a la información operativa cargada por el Cliente, el Proveedor actúa como Encargado del tratamiento y custodio tecnológico, obligándose a mantener estricta confidencialidad y aplicar controles de cifrado y aislamiento multi-empresa. El tratamiento de datos personales de los usuarios registrados se rige por nuestro Aviso de Privacidad Integral y por la Ley Federal de Protección de Datos Personales en Posesión de los Particulares (LFPDPPP), bajo supervisión de la Secretaría Anticorrupción y Buen Gobierno.

                5. PERMISOS EN DISPOSITIVOS DEL CLIENTE Y DISPONIBILIDAD
                Bajo el principio de mínimo privilegio, ni la plataforma web ni la aplicación móvil Vera Pocket solicitan permisos invasivos en los dispositivos del Cliente. Alcance de acceso sobre las capacidades del dispositivo:

                • Acceso a Internet y Red: REQUERIDO · Necesario para la comunicación cifrada con el servidor y consulta de indicadores en tiempo real.
                • Notificaciones: NO REQUERIDO · Las alertas financieras y fiscales se visualizan directamente dentro del panel de la aplicación.
                • Cámara y Micrófono: NO REQUERIDO · El sistema no captura imágenes, video ni audio; los comprobantes XML se cargan vía web.
                • Ubicación (GPS): NO REQUERIDO · La gestión contable y validación de CFDI no depende de la geolocalización del usuario.
                • Almacenamiento Externo: NO REQUERIDO · Solo se emplea memoria interna privada y cifrada para mantener activa la sesión.
                • Contactos, SMS y Llamadas: NO REQUERIDO · La plataforma no accede a la agenda, mensajes de texto ni historial telefónico del cliente.

                El Proveedor realizará sus mejores esfuerzos técnicos para mantener la continuidad operativa del servicio, pudiendo efectuar ventanas programadas de mantenimiento o actualizaciones de seguridad previa notificación en la plataforma.

                6. JURISDICCIÓN Y LEGISLACIÓN APLICABLE
                Para la interpretación, cumplimiento y ejecución de los presentes Términos y Condiciones, las partes se someten expresamente a las leyes federales vigentes en los Estados Unidos Mexicanos y a la jurisdicción de los tribunales competentes correspondientes, renunciando a cualquier otro fuero que pudiera corresponderles por razón de su domicilio presente o futuro.
            """.trimIndent(),
            onDismiss = { viewingDocument = null }
        )
    }

    // Modal de lectura nativa de Privacidad
    if (viewingDocument == "privacy") {
        LegalViewerDialog(
            title = "Aviso de Privacidad Integral",
            content = """
                AVISO DE PRIVACIDAD INTEGRAL Y CONFIDENCIALIDAD
                Conforme a la LFPDPPP · Supervisión: Secretaría Anticorrupción y Buen Gobierno
                Última actualización: Noviembre 2026 · Plataforma Vera ERP & Vera Pocket

                1. IDENTIDAD Y DOMICILIO DEL RESPONSABLE
                Vera ERP (en adelante, "el Responsable"), plataforma tecnológica de gestión empresarial, contable y fiscal para PyMEs accesible a través de https://vera.sarl y su aplicación móvil complementaria Vera Pocket, con domicilio en los Estados Unidos Mexicanos, es responsable del tratamiento, confidencialidad y salvaguarda de sus datos personales conforme a la Ley Federal de Protección de Datos Personales en Posesión de los Particulares (LFPDPPP).

                2. DATOS PERSONALES RECABADOS
                Para la operación integral del sistema web y móvil, recabamos las siguientes categorías de datos:
                - Datos de Identificación y Contacto: Nombre completo, correo electrónico institucional y teléfono de contacto.
                - Datos Fiscales y Contables: Registro Federal de Contribuyentes (RFC) de persona física o moral, régimen fiscal, domicilio fiscal y Comprobantes Fiscales Digitales por Internet (CFDI 4.0 en formato XML/PDF) de ingresos y egresos.
                - Datos Laborales y de Nómina: Registro de colaboradores, percepciones salariales, CURP, Número de Seguridad Social (NSS) y cálculo de retenciones de ley.
                - Métricas Técnicas y de Auditoría: Dirección IP, identificador de sesión cifrado, fecha y hora de aceptación expresa de términos y bitácoras de actividad operativa.

                Datos sensibles y permisos de dispositivo: Vera ERP no recaba datos personales sensibles de salud, origen étnico, creencias o datos biométricos. Asimismo, bajo el principio de mínimo privilegio, la aplicación móvil Vera Pocket utiliza exclusivamente conexión cifrada a internet y no solicita ni accede a cámara, micrófono, ubicación GPS, contactos, mensajes SMS, historial de llamadas ni almacenamiento externo del dispositivo.

                3. FINALIDADES DEL TRATAMIENTO
                Finalidades Primarias (estrictamente necesarias para prestar el servicio):
                - Autenticación de identidad, gestión de cuentas corporativas y control de acceso basado en roles (Administrador, Contador y Auditor) con aislamiento por empresa.
                - Validación estructural, emisión simulada y almacenamiento organizado de comprobantes fiscales CFDI 4.0.
                - Cálculo automatizado de retenciones de nómina conforme a las tablas vigentes de la Ley del Impuesto Sobre la Renta (LISR).
                - Generación de diagnósticos financieros preliminares, alertas de liquidez y detección de riesgos fiscales asistidos mediante Inteligencia Artificial.

                Finalidades Secundarias: No utilizamos sus datos personales ni su información contable para fines mercadotécnicos, publicitarios o de prospección comercial.

                4. CONFIDENCIALIDAD DE LA INFORMACIÓN Y MEDIDAS DE SEGURIDAD
                Toda la información fiscal, contable, bancaria y laboral cargada por el Cliente tiene carácter strictly confidencial y es propiedad exclusiva de su titular. El Responsable implementa controles administrativos, técnicos y físicos para proteger sus datos contra daño, pérdida, alteración, destrucción o acceso no autorizado:
                - Cifrado y Aislamiento: Comunicaciones protegidas mediante protocolo TLS 1.3 en tránsito, almacenamiento cifrado en reposo y segregación lógica estricta entre empresas registradas (arquitectura multi-empresa).
                - Disociación previa al procesamiento con IA: Antes de transmitir cualquier consulta financiera al módulo de Inteligencia Artificial, el sistema aplica procesos automatizados de sanitización y anonimización que enmascaran identificadores personales (como RFCs de personas físicas) y bloquean instrucciones no autorizadas.
                - Notificación de Vulneraciones: En caso de ocurrir una vulneración de seguridad que afecte de forma significativa sus derechos patrimoniales o morales, el Responsable le notificará oportunamente a través de su correo registrado para que pueda tomar las medidas preventivas correspondientes.

                5. TRANSFERENCIAS DE DATOS
                Sus datos personales no serán vendidos, cedidos ni comercializados. Únicamente se realizarán remisiones o transferencias estrictamente operativas con encargados sujetos a cláusulas de confidencialidad:
                - Proveedores de Infraestructura y Nube: Para el alojamiento seguro de la plataforma y respaldos cifrados.
                - Proveedores Autorizados de Certificación (PAC): Cuando el usuario habilite el timbrado productivo ante el Servicio de Administración Tributaria (SAT).
                - Proveedores de Inferencia de IA (Anthropic / Claude API): Se envían únicamente métricas contables y fragmentos anonimizados para generar diagnósticos en tiempo real, bajo políticas de cero retención para entrenamiento de modelos públicos.

                6. EJERCICIO DE DERECHOS ARCO, REVOCACIÓN Y PORTABILIDAD
                Usted tiene derecho a conocer qué datos tenemos de usted y las condiciones de su uso (Acceso), solicitar su corrección por ser inexactos o incompletos (Rectificación), pedir su eliminación cuando considere que no se tratan conforme a la ley (Cancelación), u oponerse al tratamiento para fines específicos (Oposición), así como revocar su consentimiento o solicitar la portabilidad de sus registros contables en formatos electrónicos estructurados (XML, CSV o JSON).

                Para ejercer cualquiera de estos derechos, envíe una solicitud al correo privacidad@vera.sarl adjuntando copia de su identificación oficial vigente (o documento que acredite la representación legal de la empresa) y la descripción clara de su petición. El Responsable comunicará la determinación adoptada en un plazo máximo de 20 días hábiles y, de resultar procedente, la hará efectiva dentro de los 15 días hábiles siguientes.

                Si considera que su derecho a la protección de datos personales ha sido vulnerado, podrá acudir ante la Secretaría Anticorrupción y Buen Gobierno.

                7. COOKIES, ALMACENAMIENTO LOCAL Y ACTUALIZACIONES
                La plataforma web y móvil emplean únicamente cookies técnicas esenciales y almacenamiento local cifrado indispensables para mantener su sesión autenticada y recordar su aceptación de términos, sin utilizar rastreadores publicitarios de terceros.

                Cualquier modificación sustancial al presente Aviso de Privacidad será publicada y notificada oportunamente dentro de la plataforma en https://vera.sarl/aviso-de-privacidad.
            """.trimIndent(),
            onDismiss = { viewingDocument = null }
        )
    }
}
