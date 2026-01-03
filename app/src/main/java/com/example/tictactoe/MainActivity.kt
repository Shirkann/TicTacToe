package com.example.tictactoe

import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.appcompat.app.AlertDialog

class MainActivity : AppCompatActivity() {

    private lateinit var turnStatus: TextView
    private lateinit var buttons: Array<Array<Button>>

    private var currentPlayer = "X"
    private val board = Array(3) { Array(3) { "" } }
    private var gameOver = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.game)

        turnStatus = findViewById(R.id.turnStatus)

        // טיפול במרווחים בסרגל העליון
        ViewCompat.setOnApplyWindowInsetsListener(turnStatus) { v, insets ->
            val topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            v.updatePadding(top = topInset)
            insets
        }


        buttons = arrayOf(
            arrayOf(findViewById(R.id.b00), findViewById(R.id.b01), findViewById(R.id.b02)),
            arrayOf(findViewById(R.id.b10), findViewById(R.id.b11), findViewById(R.id.b12)),
            arrayOf(findViewById(R.id.b20), findViewById(R.id.b21), findViewById(R.id.b22))
        )

        for (r in 0..2) {
            for (c in 0..2) {
                buttons[r][c].setOnClickListener {
                    onCellClicked(r, c)
                }
            }
        }

        updateTurnText()
    }

    private fun onCellClicked(row: Int, col: Int) {
        if (gameOver) return
        if (board[row][col].isNotEmpty()) return

        board[row][col] = currentPlayer
        buttons[row][col].text = currentPlayer
        buttons[row][col].isEnabled = false

        if (checkWinner()) {
            FinishPopup("WIN",currentPlayer)
            gameOver = true
            return
        }

        if(checkTie()) {
            FinishPopup("TIE",currentPlayer)
            gameOver = true
            return
        }

        currentPlayer = if (currentPlayer == "X") "O" else "X"
        updateTurnText()
    }

    private fun updateTurnText() {
        turnStatus.text = "תור: $currentPlayer"
    }

    private fun resetGame() {
        for (r in 0..2) {
            for (c in 0..2) {
                board[r][c] = ""
                buttons[r][c].text = ""
                buttons[r][c].isEnabled = true
            }
        }
        currentPlayer = "X"
        gameOver = false
        updateTurnText()
    }

    private fun checkTie(): Boolean {
        for (r in 0..2) {
            for (c in 0..2) {
                if (board[r][c].isEmpty()) {
                    return false
                }
            }
        }
        return true
    }
    private fun checkWinner(): Boolean {
        // שורות
        for (i in 0..2) {
            if (board[i][0] == currentPlayer &&
                board[i][1] == currentPlayer &&
                board[i][2] == currentPlayer
            ) return true
        }

        // עמודות
        for (i in 0..2) {
            if (board[0][i] == currentPlayer &&
                board[1][i] == currentPlayer &&
                board[2][i] == currentPlayer
            ) return true
        }

        // אלכסונים
        if (board[0][0] == currentPlayer &&
            board[1][1] == currentPlayer &&
            board[2][2] == currentPlayer
        ) return true

        if (board[0][2] == currentPlayer &&
            board[1][1] == currentPlayer &&
            board[2][0] == currentPlayer
        ) return true

        return false
    }



    private fun FinishPopup(state: String,winner: String) {

        val dialogView = layoutInflater.inflate(R.layout.finishpopup, null)

        val finishtext = dialogView.findViewById<TextView>(R.id.finishtext)
        val btnReset = dialogView.findViewById<Button>(R.id.btnReset)

        if (state == "TIE") {
            finishtext.text = "התוצאה היא תיקו 🤝"
        }
        if (state == "WIN") {
            finishtext.text = "$winner ניצח 🎉"
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        btnReset.setOnClickListener {
            dialog.dismiss()
            resetGame()
        }

        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(android.R.color.transparent))
    }

}
