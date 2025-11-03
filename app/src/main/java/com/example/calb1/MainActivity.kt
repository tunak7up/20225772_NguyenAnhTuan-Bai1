package com.example.calb1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calb1.ui.theme.CalB1Theme // Đảm bảo tên theme này khớp với dự án của bạn

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalB1Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    // --- Trạng thái của máy tính ---
    // Dùng rememberSaveable để giữ lại trạng thái khi xoay màn hình

    // Giá trị đang hiển thị trên màn hình
    var displayValue by rememberSaveable { mutableStateOf("0") }
    // Toán hạng đầu tiên (số trước khi bấm phép tính)
    var firstOperand by rememberSaveable { mutableStateOf<Int?>(null) }
    // Phép tính hiện tại (+, -, x, /)
    var currentOperation by rememberSaveable { mutableStateOf<String?>(null) }
    // Cờ để biết có nên xóa màn hình ở lần nhập số tiếp theo không
    // (ví dụ: sau khi bấm + hoặc =)
    var clearDisplayForNextInput by rememberSaveable { mutableStateOf(false) }

    // --- Hàm xử lý logic ---

    // Hàm thực hiện phép tính
    val performCalculation = {
        val op1 = firstOperand ?: 0 // Lấy toán hạng 1, nếu null thì là 0
        val op2 = displayValue.toIntOrNull() ?: 0 // Lấy toán hạng 2 (số đang hiển thị)

        // Xử lý chia cho 0
        if (currentOperation == "/" && op2 == 0) {
            displayValue = "Error" // Hiển thị lỗi
            firstOperand = null
            currentOperation = null
            clearDisplayForNextInput = true
        } else {
            // Thực hiện phép tính
            val result = when (currentOperation) {
                "+" -> op1 + op2
                "-" -> op1 - op2
                "x" -> op1 * op2
                "/" -> op1 / op2
                else -> op2 // Không có phép tính
            }
            displayValue = result.toString() // Hiển thị kết quả
            firstOperand = result // Lưu kết quả cho phép tính chuỗi (vd: 5 + 5 + 5)
            clearDisplayForNextInput = true
        }
    }

    // Xử lý khi bấm nút số
    val onNumberClick: (String) -> Unit = { number ->
        // Nếu đang hiển thị "Error" hoặc "0", hoặc cần xóa, thì thay thế bằng số mới
        if (displayValue == "Error" || (displayValue == "0") || clearDisplayForNextInput) {
            displayValue = number
            clearDisplayForNextInput = false
        } else {
            // Giới hạn độ dài số nhập vào (tùy chọn)
            if (displayValue.length < 10) {
                displayValue += number // Nối số vào
            }
        }
    }

    // Xử lý khi bấm nút phép tính (+, -, x, /)
    val onOperatorClick: (String) -> Unit = { op ->
        // Kiểm tra nếu người dùng bấm 5 + 5 + (thực hiện 5+5 trước)
        if (currentOperation != null && !clearDisplayForNextInput) {
            performCalculation()
        } else {
            // Lưu số đang hiển thị làm toán hạng 1
            firstOperand = displayValue.toIntOrNull() ?: 0
        }
        currentOperation = op // Lưu phép tính
        clearDisplayForNextInput = true // Đặt cờ để lần nhập số tiếp theo sẽ xóa màn hình
    }

    // Xử lý khi bấm nút =
    val onEqualsClick: () -> Unit = {
        if (currentOperation != null) {
            performCalculation() // Thực hiện phép tính
            currentOperation = null // Xóa phép tính
            firstOperand = null // Xóa toán hạng 1 (để bắt đầu phép tính mới)
        }
    }

    // Xử lý nút C: Xóa tất cả, về trạng thái ban đầu
    val onClearAllClick: () -> Unit = {
        displayValue = "0"
        firstOperand = null
        currentOperation = null
        clearDisplayForNextInput = false
    }

    // Xử lý nút CE: Xóa toán hạng hiện tại về 0
    val onClearEntryClick: () -> Unit = {
        displayValue = "0" // Chỉ xóa số đang nhập, không ảnh hưởng phép tính
    }

    // Xử lý nút BS: Xóa chữ số hàng đơn vị
    val onBackspaceClick: () -> Unit = {
        if (displayValue != "Error" && !clearDisplayForNextInput) {
            if (displayValue.length > 1) {
                displayValue = displayValue.dropLast(1) // Xóa ký tự cuối
            } else {
                displayValue = "0" // Nếu còn 1 số thì về 0
            }
        }
    }

    // --- Giao diện (UI) ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // Màn hình hiển thị kết quả
        Text(
            text = displayValue,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f) // Chiếm phần không gian còn lại
                .padding(16.dp),
            fontSize = 72.sp,
            textAlign = TextAlign.End, // Căn phải
            maxLines = 1,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Lưới các nút bấm
        Column(modifier = Modifier.fillMaxWidth()) {
            val buttonModifier = Modifier
                .weight(1f)
                .aspectRatio(1f) // Giữ tỷ lệ 1:1 (hình vuông)
                .padding(4.dp)

            // Hàng 1: CE, C, BS, /
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CalculatorButton(text = "CE", onClick = onClearEntryClick, modifier = buttonModifier, color = MaterialTheme.colorScheme.secondaryContainer)
                CalculatorButton(text = "C", onClick = onClearAllClick, modifier = buttonModifier, color = MaterialTheme.colorScheme.secondaryContainer)
                CalculatorButton(text = "BS", onClick = onBackspaceClick, modifier = buttonModifier, color = MaterialTheme.colorScheme.secondaryContainer)
                CalculatorButton(text = "/", onClick = { onOperatorClick("/") }, modifier = buttonModifier, color = MaterialTheme.colorScheme.tertiaryContainer)
            }
            // Hàng 2: 7, 8, 9, x
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CalculatorButton(text = "7", onClick = { onNumberClick("7") }, modifier = buttonModifier)
                CalculatorButton(text = "8", onClick = { onNumberClick("8") }, modifier = buttonModifier)
                CalculatorButton(text = "9", onClick = { onNumberClick("9") }, modifier = buttonModifier)
                CalculatorButton(text = "x", onClick = { onOperatorClick("x") }, modifier = buttonModifier, color = MaterialTheme.colorScheme.tertiaryContainer)
            }
            // Hàng 3: 4, 5, 6, -
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CalculatorButton(text = "4", onClick = { onNumberClick("4") }, modifier = buttonModifier)
                CalculatorButton(text = "5", onClick = { onNumberClick("5") }, modifier = buttonModifier)
                CalculatorButton(text = "6", onClick = { onNumberClick("6") }, modifier = buttonModifier)
                CalculatorButton(text = "-", onClick = { onOperatorClick("-") }, modifier = buttonModifier, color = MaterialTheme.colorScheme.tertiaryContainer)
            }
            // Hàng 4: 1, 2, 3, +
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CalculatorButton(text = "1", onClick = { onNumberClick("1") }, modifier = buttonModifier)
                CalculatorButton(text = "2", onClick = { onNumberClick("2") }, modifier = buttonModifier)
                CalculatorButton(text = "3", onClick = { onNumberClick("3") }, modifier = buttonModifier)
                CalculatorButton(text = "+", onClick = { onOperatorClick("+") }, modifier = buttonModifier, color = MaterialTheme.colorScheme.tertiaryContainer)
            }
            // Hàng 5: +/-, 0, ., =
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                // Nút +/- và . không được yêu cầu (chỉ làm số nguyên)
                // nên ta để trống hoặc vô hiệu hóa
                Spacer(modifier = buttonModifier) // Nút +/-
                CalculatorButton(text = "0", onClick = { onNumberClick("0") }, modifier = buttonModifier)
                Spacer(modifier = buttonModifier) // Nút .
                CalculatorButton(text = "=", onClick = onEqualsClick, modifier = buttonModifier, color = MaterialTheme.colorScheme.primaryContainer)
            }
        }
    }
}

// Composable (thành phần UI) tùy chỉnh cho nút bấm
@Composable
fun CalculatorButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondaryContainer,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp), // Bo góc
        colors = ButtonDefaults.buttonColors(containerColor = color),
        enabled = enabled
    ) {
        Text(text = text, fontSize = 24.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorScreenPreview() {
    CalB1Theme {
        CalculatorScreen()
    }
}