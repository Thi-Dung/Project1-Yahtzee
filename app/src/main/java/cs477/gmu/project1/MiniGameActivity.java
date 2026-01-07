package cs477.gmu.project1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Arrays;
import java.util.Random;
import android.view.View;




public class MiniGameActivity extends AppCompatActivity {

    private int[] values = new int[5];
    int rollsLeft = 3;
    int total=0;
    int turn=7;

    final private int[] Face ={R.drawable.die_one, R.drawable.die_two, R.drawable.die_three, R.drawable.die_four,R.drawable.die_five,R.drawable.die_six};

    private Button rollButton, scoreButton;
    private TextView scoreLabel;
    private ToggleButton[] dice;

    private RadioGroup optionRadioGroup;
    final private RadioButton[] radioButton = new RadioButton[7];
    private Random random = new Random();
    private final boolean[] categoryUsed = new boolean [7]; // at false at first mean not used.



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mini_game);
        rollButton = findViewById(R.id.rollButton);
        scoreButton = findViewById(R.id.scoreButton);
        scoreLabel = findViewById(R.id.score);
        optionRadioGroup = findViewById(R.id.optionRadioGroup);

        dice = new ToggleButton[5];
        dice[0] = findViewById(R.id.die_one);
        dice[1] = findViewById(R.id.die_two);
        dice[2] = findViewById(R.id.die_three);
        dice[3] = findViewById(R.id.die_four);
        dice[4] = findViewById(R.id.die_five);

        radioButton[0] = findViewById(R.id.ones);
        radioButton[1] = findViewById(R.id.twos);
        radioButton[2] = findViewById(R.id.threes);
        radioButton[3] = findViewById(R.id.fours);
        radioButton[4] = findViewById(R.id.fives);
        radioButton[5] = findViewById(R.id.sixes);
        radioButton[6] = findViewById(R.id.yahtzee);
        Arrays.fill(categoryUsed, Boolean.FALSE);



        startUp();

        //This one keep track for the case: after the first roll you set rollButton text to "Roll chosen!"
        //and disable the button until the user selects at least one die.
        //This listener listen to if the dice are checked .
        // We Enable the roll button again
//        for(ToggleButton d: dice) {
//            d.setOnClickListener(v-> {
//                if (rollsLeft ==0 ) {
//                    rollButton.setEnabled(false);
//                    return;
//                }
//
//            });
//        }
        //RadioGroup: when the user picks a category, enable the score button with a PREVIEW.
        // Do NOT loop all radios; the group already knows which one is selected.
        optionRadioGroup.setOnCheckedChangeListener((group,checkedID)->{
            updateScorePreview(checkedID);
        });

        rollButton.setOnClickListener(v -> {
            if(rollsLeft==0){
                rollButton.setEnabled(false);
                return;
            }if(rollsLeft==3){
                for(int i =0; i<dice.length;i++){
                    int ran = random.nextInt(6)+1;
                    values[i]= ran;
                    dice[i].setBackgroundResource(Face[ran-1]);
                    dice[i].setChecked(false);
                }
                rollsLeft--;
                rollButton.setText("Roll chosen!");
                return;
            }else{
                //find the id of dices are checked and roll them?
                boolean anyChecked=false;

                for (int i = 0; i < dice.length; i++) {
                    // check if there is any checked dice
                    if (dice[i].isChecked()) {
                        anyChecked=true;
                        int ran = random.nextInt(6) + 1;
                        values[i] = ran;
                        dice[i].setBackgroundResource(Face[ran - 1]);
                        dice[i].setChecked(false);
                    }
                }//for loop

                if(!anyChecked){
                    return;
                }
                rollsLeft--;
                if (rollsLeft == 0) {
                    rollButton.setEnabled(false);
                    rollButton.setText("Roll all Dice");
                    return;
                } else{
                    rollButton.setText("Roll chosen!");
                }

            }//else


        });
        scoreButton.setOnClickListener(v -> {

            if(turn==0){
                //Display option for user to choose play again or exit the game
                showGameOverDialog();
                return;
            }else{
                int checkedID = optionRadioGroup.getCheckedRadioButtonId();
                int numID = -1;
                if (checkedID == R.id.ones)      numID = 0;
                else if (checkedID == R.id.twos) numID = 1;
                else if (checkedID == R.id.threes) numID = 2;
                else if (checkedID == R.id.fours)  numID = 3;
                else if (checkedID == R.id.fives)  numID = 4;
                else if (checkedID == R.id.sixes)  numID = 5;
                else if (checkedID == R.id.yahtzee)numID = 6;
                else numID = -1;
                if(numID ==-1 || categoryUsed[numID]) {
                    scoreButton.setEnabled(false);
                    scoreButton.setText("");
                    return;
                }
                int appear=0;
                int point=0;


                if(numID<6){
                    for(int l :values){
                        if(numID+1==l){
                            appear++;
                        }
                    }
                    point=appear*(numID+1);
                }
                else{
                    point=50;
                    for(int k: values){
                        if(k !=values[0]) {
                            point = 0;
                            break;
                        }
                    }

                }
                total+=point;
                scoreLabel.setText(String.valueOf(total));
                categoryUsed[numID]=true;
                radioButton[numID].setEnabled(false);
                turn--;

                if(turn==0){
                    rollButton.setEnabled(false);
                    scoreButton.setEnabled(false);
                    scoreButton.setText("");
                    //Display option for user to choose play again or exit the game
                    showGameOverDialog();
                    return;

                }
                rollsLeft = 3;
                rollButton.setEnabled(true);
                rollButton.setText("Roll all Dice");
                optionRadioGroup.clearCheck();
                scoreButton.setEnabled(false);
                scoreButton.setText("");
                for (ToggleButton d : dice) d.setChecked(true);

            }

        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }


    private void updateScorePreview(int checkedID){
        if(checkedID== View.NO_ID){
            scoreButton.setEnabled(false);
            scoreButton.setText("");
            return;
        }

        int numID = -1;
        if (checkedID == R.id.ones)      numID = 0;
        else if (checkedID == R.id.twos) numID = 1;
        else if (checkedID == R.id.threes) numID = 2;
        else if (checkedID == R.id.fours)  numID = 3;
        else if (checkedID == R.id.fives)  numID = 4;
        else if (checkedID == R.id.sixes)  numID = 5;
        else if (checkedID == R.id.yahtzee)numID = 6;
        else numID = -1;

        if(numID ==-1 || categoryUsed[numID]) {
            scoreButton.setEnabled(false);
            scoreButton.setText("");
            return;
        }
        int appear=0;
        int point=0;

        if(numID<6){
            for(int v :values){
                if(numID+1==v){
                    appear++;
                }
            }
            point=appear*(numID+1);
        }
        else{
            point=50;
            for(int v: values){
                if(v!=values[0]) {
                    point = 0;
                    break;
                }
            }

        }
        scoreButton.setEnabled(true);
        scoreButton.setText("Add "+ point +" points to total");

    }

    private boolean anyDieChecked(){
        for(ToggleButton d: dice){
            if(d.isChecked()){
                return true;
            }
        }
        return false;
    }

    private void startUp(){
        rollButton.setEnabled(true);
        rollButton.setText("Roll all Dice");
        scoreButton.setEnabled(false);
        scoreButton.setText("");
        scoreLabel.setText("0");
        optionRadioGroup.clearCheck();

        for(int i=0; i<dice.length;i++){
            int ran= random.nextInt(6)+1;
            values[i]=ran;
            dice[i].setBackgroundResource(Face[ran-1]);
            dice[i].setChecked(true);
        }

    }

    private void showGameOverDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Score = " +total)
                .setMessage("Play again?")
                .setPositiveButton("Play again", (d, w) -> {
                    java.util.Arrays.fill(categoryUsed, false);
                    total = 0;
                    turn = 7;
                    scoreLabel.setText("0");
                    int[] ids = { R.id.ones, R.id.twos, R.id.threes, R.id.fours, R.id.fives, R.id.sixes, R.id.yahtzee };
                    for (int id : ids) ((RadioButton) findViewById(id)).setEnabled(true);
                    startUp();
                })
                .setNegativeButton("Exit", (d, w) -> finish())
                .show();
    }
}