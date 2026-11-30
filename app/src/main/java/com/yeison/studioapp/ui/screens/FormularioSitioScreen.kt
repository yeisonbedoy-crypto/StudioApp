package com.yeison.studioapp.ui.screens

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yeison.studioapp.R
import com.yeison.studioapp.ui.components.StudioTopBar
import com.yeison.studioapp.viewmodel.SitioFormViewModel
import com.yeison.studioapp.viewmodel.aFechaONull
import java.time.Instant
import java.time.ZoneOffset

/**
 * Formulario de alta y edición de un sitio (fase 2).
 *
 * - Campos con OutlinedTextField; el estado vive en [SitioFormViewModel] (sobrevive a la rotación).
 * - Checkbox "Monitorizar este sitio".
 * - Validación dinámica: el botón Guardar está deshabilitado mientras el formulario no sea válido.
 *
 * @param sitioId null = alta; un id = edición de ese sitio (llega por la ruta editar/{sitioId}).
 * @param onAbrirMenu presente cuando se llega desde el Drawer ("Añadir sitio").
 * @param onVolver presente en modo edición (flecha atrás).
 * @param onTerminado se llama cuando el ViewModel confirma que se ha guardado.
 */
@Composable
fun FormularioSitioScreen(
    sitioId: Int?,
    viewModel: SitioFormViewModel,
    onAbrirMenu: (() -> Unit)?,
    onVolver: (() -> Unit)?,
    onTerminado: () -> Unit
) {
    // Modo edición: carga el sitio una sola vez (el ViewModel ignora llamadas repetidas al rotar).
    LaunchedEffect(sitioId) { if (sitioId != null) viewModel.cargarParaEditar(sitioId) }
    // Cuando el ViewModel marca "guardado", volvemos a la pantalla anterior.
    LaunchedEffect(viewModel.guardado) { if (viewModel.guardado) onTerminado() }

    val f = viewModel.formState
    val esEdicion = sitioId != null

    Scaffold(
        topBar = {
            StudioTopBar(
                titulo = stringResource(if (esEdicion) R.string.titulo_editar_sitio else R.string.titulo_nuevo_sitio),
                onAbrirMenu = onAbrirMenu,
                onVolver = onVolver
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()                              // el teclado no tapa el campo activo
                .verticalScroll(rememberScrollState())     // en horizontal o en pantallas pequeñas no cabe
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Seccion(stringResource(R.string.form_seccion_sitio)) {
                OutlinedTextField(
                    value = f.nombre,
                    onValueChange = viewModel::onNombreChange,
                    label = { Text(stringResource(R.string.label_nombre)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                val errorUrl = f.url.isNotEmpty() && !f.urlValida
                OutlinedTextField(
                    value = f.url,
                    onValueChange = viewModel::onUrlChange,
                    label = { Text(stringResource(R.string.label_url)) },
                    isError = errorUrl,
                    supportingText = {
                        Text(stringResource(if (errorUrl) R.string.error_url else R.string.ayuda_url))
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = f.cliente,
                    onValueChange = viewModel::onClienteChange,
                    label = { Text(stringResource(R.string.label_cliente)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Seccion(stringResource(R.string.form_seccion_caducidades)) {
                CampoFecha(
                    valor = f.sslCaduca,
                    onCambio = viewModel::onSslChange,
                    etiqueta = stringResource(R.string.label_ssl),
                    esValido = f.sslValida,
                    ayuda = R.string.ayuda_ssl_automatica   // Sprint 11: se rellena sola al comprobar
                )
                CampoFecha(
                    valor = f.dominioCaduca,
                    onCambio = viewModel::onDominioChange,
                    etiqueta = stringResource(R.string.label_dominio),
                    esValido = f.dominioValido
                )
            }

            Seccion(stringResource(R.string.form_seccion_monitorizacion)) {
                OutlinedTextField(
                    value = f.ultimoDeploy,
                    onValueChange = viewModel::onDeployChange,
                    label = { Text(stringResource(R.string.label_deploy)) },
                    supportingText = { Text(stringResource(R.string.ayuda_deploy)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )
                // Toda la fila es pulsable (texto incluido), no solo la casilla.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = f.monitorizado,
                            role = Role.Checkbox,
                            onValueChange = viewModel::onMonitorizadoChange
                        )
                        .padding(vertical = 8.dp)
                ) {
                    Checkbox(checked = f.monitorizado, onCheckedChange = null)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(stringResource(R.string.label_monitorizar), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = stringResource(R.string.ayuda_monitorizar),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.form_campos_obligatorios),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // Validación dinámica (fase 2): deshabilitado mientras falten datos o haya errores.
            Button(
                onClick = viewModel::guardar,
                enabled = f.esValido,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(stringResource(if (esEdicion) R.string.btn_guardar_cambios else R.string.btn_guardar))
            }
        }
    }
}

/** Tarjeta blanca con un título pequeño que agrupa campos relacionados. */
@Composable
private fun Seccion(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        // Sprint 12: sin borde y con las esquinas del tema, como el resto de tarjetas.
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            contenido()
        }
    }
}

/**
 * Campo de fecha: se puede escribir "AAAA-MM-DD" o elegir en el calendario (DatePickerDialog).
 * El valor siempre se guarda como texto en el estado del formulario; el ViewModel lo valida.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampoFecha(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    esValido: Boolean,
    @StringRes ayuda: Int = R.string.ayuda_fecha
) {
    var mostrarCalendario by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = !esValido,
        supportingText = { Text(stringResource(if (esValido) ayuda else R.string.error_fecha)) },
        trailingIcon = {
            IconButton(onClick = { mostrarCalendario = true }) {
                Icon(Icons.Default.DateRange, contentDescription = stringResource(R.string.cd_elegir_fecha))
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth()
    )

    if (mostrarCalendario) {
        // El DatePicker trabaja en milisegundos UTC: convertimos desde/hacia LocalDate.
        val inicial = valor.aFechaONull()?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        val estado = rememberDatePickerState(initialSelectedDateMillis = inicial)
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { ms ->
                        onCambio(Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().toString())
                    }
                    mostrarCalendario = false
                }) { Text(stringResource(R.string.btn_aceptar)) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) { Text(stringResource(R.string.btn_cancelar)) }
            }
        ) {
            DatePicker(state = estado)
        }
    }
}
