package com.starowl.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starowl.app.data.local.ParentLockMode
import com.starowl.app.ui.theme.CoralSoft
import com.starowl.app.ui.theme.TextSecondary
import kotlin.random.Random

@Composable
fun ParentLockDialog(
    lockMode: ParentLockMode,
    expectedPin: String,
    title: String = "请爸爸或妈妈确认",
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    val factorA = remember { Random.nextInt(3, 10) }
    val factorB = remember { Random.nextInt(3, 10) }
    val expectedMathAnswer = factorA * factorB

    var input by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "🔒 $title", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (lockMode == ParentLockMode.MATH) {
                    Text(
                        text = "请计算下面算式以继续操作：",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "$factorA × $factorB = ?",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "请输入 4 位家长密码（默认 1234）：",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }

                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        if (it.length <= 4 && it.all { ch -> ch.isDigit() }) {
                            input = it
                            errorMsg = null
                        }
                    },
                    singleLine = true,
                    label = { Text(if (lockMode == ParentLockMode.MATH) "输入答案" else "输入4位密码") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = if (lockMode == ParentLockMode.PIN) {
                        PasswordVisualTransformation()
                    } else {
                        androidx.compose.ui.text.input.VisualTransformation.None
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(text = errorMsg!!, color = CoralSoft, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ok = if (lockMode == ParentLockMode.MATH) {
                        input.toIntOrNull() == expectedMathAnswer
                    } else {
                        input == expectedPin
                    }
                    if (ok) {
                        onUnlocked()
                    } else {
                        errorMsg = if (lockMode == ParentLockMode.MATH) "答案不对哦，再算一下吧" else "密码不正确"
                    }
                }
            ) {
                Text("确认")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
