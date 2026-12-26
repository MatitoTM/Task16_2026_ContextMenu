package com.example.task16_2026_contextmenu;

import android.graphics.Color;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;


/**
 * מחלקה הראשית של אפליקציית המחשבון.
 * מאפשרת קליטת שני מספרים וביצוע ארבע פעולות החשבון הבסיסיות ואיפוס
 * באמצעות תפריט הקשר (Context Menu) הנפתח בלחיצה ארוכה על שדה התוצאה.
 */
public class MainActivity extends AppCompatActivity implements View.OnCreateContextMenuListener, View.OnLongClickListener {

    EditText etNum1, etNum2;
    TextView tvResult;

    String s1;
    String s2;

    /**
     * אתחול המסך, קישור רכיבי הממשק והגדרת מאזין ללחיצה ארוכה על שדה התוצאה.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNum1 = findViewById(R.id.etNum1);
        etNum2 = findViewById(R.id.etNum2);
        tvResult = findViewById(R.id.tvResult);

        tvResult.setOnLongClickListener(this);
    }

    /**
     * בדיקת תקינות הקלט בעת לחיצה ארוכה על שדה התוצאה.
     * אם הקלט לא תקין – מוצגת שגיאה ופתיחת התפריט נחסמת.
     * אם הקלט תקין – נרשם מאזין ליצירת תפריט ההקשר.
     *
     * @param view הרכיב שעליו בוצעה הלחיצה הארוכה.
     * @return true כדי לחסום את פתיחת התפריט (בקלט שגוי), false כדי לאפשר לתפריט להיפתח.
     */
    @Override
    public boolean onLongClick(View view) {

        s1 = etNum1.getText().toString();
        s2 = etNum2.getText().toString();

        boolean valid = true;
        if (!isValidDouble(s1)) {
            etNum1.setText("");
            etNum1.setHint("קלט לא תקין! נא להזין מספרים חוקיים");
            etNum1.setHintTextColor(Color.RED);
            valid = false;
        }
        if (!isValidDouble(s2)) {
            etNum2.setText("");
            etNum2.setHint("קלט לא תקין! נא להזין מספרים חוקיים");
            etNum2.setHintTextColor(Color.RED);
            valid = false;
        }
        if (!valid) {
            tvResult.setText("שגיאה");
            return true;
        }

        tvResult.setOnCreateContextMenuListener(this);
        return false;
    }

    /**
     * יצירת תפריט ההקשר עם ארבע פעולות החשבון ופעולת ניקוי (C).
     *
     * @param menu     התפריט שאליו מוסיפים את הפריטים.
     * @param v        הרכיב שעליו בוצעה הלחיצה הארוכה.
     * @param menuInfo מידע נוסף על יצירת התפריט.
     */
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {

        menu.setHeaderTitle("פעולות חשבון");
        menu.add("+");
        menu.add("-");
        menu.add("*");
        menu.add("/");
        menu.add("C");

        super.onCreateContextMenu(menu, v, menuInfo);
    }

    /**
     * טיפול בבחירת פעולה מתוך תפריט ההקשר, ביצוע החישוב והצגת התוצאה.
     *
     * @param item הפריט שנבחר על ידי המשתמש מתוך התפריט.
     * @return true אם האירוע טופל בהצלחה, אחרת ערך החזרה ממחלקת האב.
     */
    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {

        String oper = item.getTitle().toString();

        etNum1.setHint("מספר ראשון");
        etNum1.setHintTextColor(Color.parseColor("#64748B"));
        etNum2.setHint("מספר שני");
        etNum2.setHintTextColor(Color.parseColor("#64748B"));

        if (oper.equals("C")) {
            etNum1.setText("");
            etNum2.setText("");
            tvResult.setText("לחיצה ארוכה כאן לבחירת פעולה");
            return super.onContextItemSelected(item);
        }

        double num1 = Double.parseDouble(s1);
        double num2 = Double.parseDouble(s2);
        double result = 0;

        if (oper.equals("+")) {
            result = num1 + num2;
        } else if (oper.equals("-")) {
            result = num1 - num2;
        } else if (oper.equals("*")) {
            result = num1 * num2;
        } else if (oper.equals("/")) {
            if (num2 == 0) {
                etNum2.setText("");
                etNum2.setHint("שגיאה: לא ניתן לחלק באפס!");
                etNum2.setHintTextColor(Color.RED);
                tvResult.setText("שגיאה");
                return true;
            }
            result = num1 / num2;
        }
        tvResult.setText(formatNumber(result));

        return super.onContextItemSelected(item);
    }

    /**
     * בדיקה האם מחרוזת מייצגת מספר ממשי (double) תקין.
     *
     * @param str המחרוזת לבדיקה.
     * @return true אם המחרוזת היא מספר תקין, אחרת false.
     */
    public static boolean isValidDouble(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }

        int startIndex = 0;

        if (str.charAt(0) == '-') {
            if (str.length() == 1) {
                return false;
            }
            startIndex = 1;
        }

        boolean hasDecimalPoint = false;
        boolean hasDigits = false;

        for (int i = startIndex; i < str.length(); i++) {
            char c = str.charAt(i);
            if (Character.isDigit(c)) {
                hasDigits = true;
            } else if (c == '.') {
                if (hasDecimalPoint) {
                    return false;
                }
                hasDecimalPoint = true;
            } else {
                return false;
            }
        }
        return hasDigits;
    }

    /**
     * מעצב את המספר לתצוגה קריאה: ללא נקודה עשרונית למספרים שלמים,
     * קיצור ספרות למספרים עשרוניים ארוכים, או כתיב מדעי למספרים גדולים מאוד.
     *
     * @param num המספר לעיצוב.
     * @return מחרוזת מעוצבת להצגה.
     */
    public static String formatNumber(double num) {
        String text;
        if (num == (int) num) {
            text = String.valueOf((int) num);
        } else {
            text = String.valueOf(num);
        }

        if (text.length() <= 8) {
            return text;
        }

        if (Math.abs(num) < 100000) {
            return text.substring(0, 8);
        }

        int power = 0;
        double temp = Math.abs(num);
        while (temp >= 100000) {
            temp = temp / 10;
            power++;
        }
        if (num < 0) {
            temp = -temp;
        }
        String base = String.valueOf((int) temp);
        return base + "e+" + power;
    }
}