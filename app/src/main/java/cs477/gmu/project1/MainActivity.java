package cs477.gmu.project1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private Button miniGameButton;
    private Button fullGameButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        miniGameButton= findViewById(R.id.miniGameButton);
        fullGameButton= findViewById(R.id.fullGameButton);

        miniGameButton.setOnClickListener(v->{
            Intent i= new Intent (this, MiniGameActivity.class);
            startActivity(i);

        });

        fullGameButton.setOnClickListener(v->{
            Intent i= new Intent ( this, FullGameActivity.class);
            startActivity(i);
        });






        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}