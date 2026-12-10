package com.example.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.OnRoyalGold
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SignalCrimson

@Composable
internal fun AdminFileLockTab(
  pyLockState: PyLockToolState,
  onPickFileUri: (Uri) -> Unit,
  onLockSelectedFile: (mode: PyLockPasswordMode, customPassword: String, keepExactName: Boolean, validityDays: Int) -> Unit,
  onUnlockSelectedFile: (mode: PyLockPasswordMode, customPassword: String) -> Unit,
  onDirectDownload: ((fileName: String, mimeType: String) -> Unit) -> Unit,
  onClearTool: () -> Unit,
  onClearMessages: () -> Unit,
  onShowNotice: (String) -> Unit,
) {
  val context = LocalContext.current
  var useRailwayPyShield by remember { mutableStateOf(true) }
  var validityDaysInput by remember { mutableStateOf("30") }
  val rawParsedDays = validityDaysInput.trim().toIntOrNull()
  val parsedValidityDays = when {
    rawParsedDays == null -> 30
    rawParsedDays <= 0 -> 0
    else -> rawParsedDays.coerceIn(1, 3650)
  }
  val validityBadge = if (parsedValidityDays <= 0) "Lifetime" else "${parsedValidityDays}d"
  val effectiveMode = if (pyLockState.isPythonFile && useRailwayPyShield) {
    PyLockPasswordMode.RAILWAY_A9X_SHIELD
  } else {
    PyLockPasswordMode.APP_EXCLUSIVE
  }

  val filePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      onPickFileUri(uri)
    }
  }

  val fileExportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("*/*"),
  ) { uri ->
    val bytes = if (pyLockState.outputBytes.isNotEmpty()) {
      pyLockState.outputBytes
    } else {
      pyLockState.encryptedCode.toByteArray(Charsets.UTF_8)
    }
    if (uri != null && bytes.isNotEmpty()) {
      try {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          out.write(bytes)
          out.flush()
        }
        onShowNotice("Saved ${pyLockState.outputFileName.ifBlank { "locked_file" }} successfully!")
      } catch (t: Throwable) {
        onShowNotice("Failed to save file: ${t.localizedMessage ?: "Write error"}")
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.6f)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("admin_file_lock_card"),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Default.Lock,
              contentDescription = null,
              tint = RoyalGold,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "App-Only Hidden Encryption",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = RoyalGold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Surface(
            color = NeonEmerald.copy(alpha = 0.16f),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(0.8.dp, NeonEmerald.copy(alpha = 0.6f)),
          ) {
            Text(
              text = "HIDDEN SHIELD",
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
              ),
              color = NeonEmerald,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }

        Text(
          text = "Lock .py scripts or any file with the built-in hidden app key — only ARIYAN GLORY PRO can decrypt & run them.",
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (pyLockState.sourceFileName.isBlank()) {
          Surface(
            onClick = {
              onClearMessages()
              filePickerLauncher.launch(arrayOf("*/*"))
            },
            shape = RoundedCornerShape(14.dp),
            color = ElectricCyan.copy(alpha = 0.09f),
            border = BorderStroke(1.2.dp, ElectricCyan.copy(alpha = 0.7f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("admin_file_lock_pick_btn"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = AppIcons.OpenInNew,
                contentDescription = "Upload file",
                tint = ElectricCyan,
                modifier = Modifier.size(24.dp),
              )
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "Upload File to Lock or Unlock",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = ElectricCyan,
                )
                Text(
                  text = "Supports .py scripts, .A9X vaults & any binary (max 10 MB)",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        } else {
          Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
              1.dp,
              (if (pyLockState.syntaxValid) NeonEmerald else SignalAmber).copy(alpha = 0.6f),
            ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = 11.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "${pyLockState.sourceFileName} (${pyLockState.sourceBytes} B)",
                  fontFamily = JetBrainsMonoFamily,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = ElectricCyan,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (pyLockState.detectedLockFormat.isNotBlank()) {
                  Text(
                    text = pyLockState.detectedLockFormat,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 9.5.sp,
                    color = RoyalGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Text(
                  text = pyLockState.syntaxMessage.ifBlank { "Uploaded" },
                  fontFamily = JetBrainsMonoFamily,
                  fontSize = 9.5.sp,
                  color = if (pyLockState.syntaxValid) NeonEmerald else SignalCrimson,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              OutlinedButton(
                onClick = {
                  onClearMessages()
                  filePickerLauncher.launch(arrayOf("*/*"))
                },
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                modifier = Modifier
                  .height(40.dp)
                  .testTag("admin_file_lock_pick_btn"),
              ) {
                Text("Replace", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
              }
              IconButton(
                onClick = {
                  onClearTool()
                  onShowNotice("Cleared uploaded file from locker.")
                },
                modifier = Modifier
                  .size(44.dp)
                  .testTag("admin_file_lock_clear_btn"),
              ) {
                Icon(
                  imageVector = AppIcons.DeleteOutline,
                  contentDescription = "Remove uploaded file",
                  tint = SignalCrimson,
                  modifier = Modifier.size(19.dp),
                )
              }
            }
          }
        }

        Surface(
          color = Color(0xFF00E5A3).copy(alpha = 0.11f),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, Color(0xFF00E5A3).copy(alpha = 0.55f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = Color(0xFF00E5A3),
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "App-Only Hidden Shield Active — encrypted automatically with the app's hidden master key.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, lineHeight = 14.sp),
                color = Color(0xFFA7F3D0),
                modifier = Modifier.weight(1f),
              )
            }

            if (pyLockState.isPythonFile && !pyLockState.isAlreadyLockedFile) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Surface(
                  onClick = {
                    useRailwayPyShield = true
                    onClearMessages()
                  },
                  shape = RoundedCornerShape(999.dp),
                  color = if (useRailwayPyShield) ElectricCyan.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                  border = BorderStroke(
                    1.dp,
                    if (useRailwayPyShield) ElectricCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                  ),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("admin_a9x_format_railway_py"),
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Text(
                      text = "App-Only (.py)",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (useRailwayPyShield) FontWeight.ExtraBold else FontWeight.SemiBold,
                      ),
                      color = if (useRailwayPyShield) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Surface(
                  onClick = {
                    useRailwayPyShield = false
                    onClearMessages()
                  },
                  shape = RoundedCornerShape(999.dp),
                  color = if (!useRailwayPyShield) RoyalGold.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                  border = BorderStroke(
                    1.dp,
                    if (!useRailwayPyShield) RoyalGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                  ),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("admin_a9x_format_binary"),
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Text(
                      text = "Vault Binary (.A9X)",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (!useRailwayPyShield) FontWeight.ExtraBold else FontWeight.SemiBold,
                      ),
                      color = if (!useRailwayPyShield) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }

            if (!pyLockState.isAlreadyLockedFile) {
              Text(
                text = "Validity Duration ($validityBadge)",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.Bold,
                ),
                color = Color(0xFF00E5A3),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                listOf(1 to "1d", 7 to "7d", 30 to "30d", 0 to "Lifetime").forEach { (days, label) ->
                  val active = parsedValidityDays == days
                  Surface(
                    onClick = {
                      validityDaysInput = days.toString()
                      onClearMessages()
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = if (active) Color(0xFF00E5A3).copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                      1.dp,
                      if (active) Color(0xFF00E5A3) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    ),
                    modifier = Modifier
                      .weight(1f)
                      .height(38.dp)
                      .testTag("admin_a9x_days_chip_$days"),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.Center,
                    ) {
                      Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                          fontSize = 10.5.sp,
                          fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                        ),
                        color = if (active) Color(0xFF00E5A3) else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
              }
              OutlinedTextField(
                value = validityDaysInput,
                onValueChange = { raw ->
                  val digitsOnly = raw.filter { it.isDigit() }.take(4)
                  validityDaysInput = digitsOnly
                  onClearMessages()
                },
                singleLine = true,
                enabled = !pyLockState.isProcessing,
                label = { Text("Custom Validity Days (0 = Lifetime)", fontSize = 11.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                textStyle = TextStyle(fontFamily = JetBrainsMonoFamily, fontSize = 12.5.sp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("admin_a9x_validity_days_input"),
              )
            }
          }
        }

        AnimatedVisibility(visible = !pyLockState.error.isNullOrBlank()) {
          Surface(
            color = SignalCrimson.copy(alpha = 0.14f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, SignalCrimson.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(AppIcons.ErrorOutline, contentDescription = null, tint = SignalCrimson, modifier = Modifier.size(16.dp))
              Text(pyLockState.error.orEmpty(), style = MaterialTheme.typography.labelSmall, color = SignalCrimson)
            }
          }
        }

        AnimatedVisibility(visible = !pyLockState.success.isNullOrBlank()) {
          Surface(
            color = NeonEmerald.copy(alpha = 0.14f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
              Text(pyLockState.success.orEmpty(), style = MaterialTheme.typography.labelSmall, color = NeonEmerald)
            }
          }
        }

        if (pyLockState.isAlreadyLockedFile) {
          Button(
            onClick = { onUnlockSelectedFile(effectiveMode, "") },
            enabled = !pyLockState.isProcessing,
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF02151B)),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("admin_file_unlock_btn"),
          ) {
            if (pyLockState.isProcessing) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF02151B))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Decrypting & Verifying…", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            } else {
              Text("Unlock & Verify Locked File", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
          }
        } else {
          Button(
            onClick = { onLockSelectedFile(effectiveMode, "", false, parsedValidityDays) },
            enabled = !pyLockState.isProcessing &&
              (pyLockState.sourceRawBytes.isNotEmpty() || pyLockState.sourceContent.isNotBlank()) &&
              (!pyLockState.isPythonFile || pyLockState.syntaxValid),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = OnRoyalGold),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("admin_file_lock_encrypt_btn"),
          ) {
            if (pyLockState.isProcessing) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = OnRoyalGold)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Encrypting & Locking…", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            } else {
              Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (effectiveMode == PyLockPasswordMode.RAILWAY_A9X_SHIELD) {
                  "Lock App-Only (.py · $validityBadge)"
                } else {
                  "Cloak App-Only (.A9X · $validityBadge)"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              )
            }
          }
        }

        AnimatedVisibility(visible = pyLockState.hasOutput) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  onDirectDownload { fallbackName, _ ->
                    fileExportLauncher.launch(fallbackName)
                  }
                },
                enabled = !pyLockState.isProcessing,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color(0xFF03170E)),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("admin_file_lock_download_btn"),
              ) {
                Icon(AppIcons.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Direct Download",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              OutlinedButton(
                onClick = {
                  fileExportLauncher.launch(pyLockState.outputFileName.ifBlank { "locked_file.A9X" })
                },
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, RoyalGold),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalGold),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("admin_file_lock_save_btn"),
              ) {
                Text("Save As…", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (pyLockState.encryptedCode.isNotEmpty()) {
                OutlinedButton(
                  onClick = {
                    copyAdminText(context, pyLockState.outputFileName.ifBlank { "Locked Script" }, pyLockState.encryptedCode)
                    onShowNotice("Copied ${pyLockState.outputFileName} (${pyLockState.encryptedCode.length} chars).")
                  },
                  shape = RoundedCornerShape(999.dp),
                  border = BorderStroke(1.dp, ElectricCyan),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("admin_file_lock_copy_btn"),
                ) {
                  Icon(AppIcons.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(modifier = Modifier.width(5.dp))
                  Text("Copy Text", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
              }
              OutlinedButton(
                onClick = {
                  onClearTool()
                  onShowNotice("Cleared output from File Lock workspace.")
                },
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, SignalCrimson),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SignalCrimson),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("admin_file_lock_delete_btn"),
              ) {
                Icon(AppIcons.DeleteOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Clear", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
  }
}
