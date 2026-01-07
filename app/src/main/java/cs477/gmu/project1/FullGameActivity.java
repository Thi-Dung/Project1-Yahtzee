package cs477.gmu.project1;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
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
import java.util.Random;
public class FullGameActivity extends AppCompatActivity {
    private Button rollButton, scoreButton;
    private RadioGroup firstRadioGroup, secondRadioGroup, chosenRadioGroup;
    private RadioGroup.OnCheckedChangeListener categorySyncListener;

    private TextView scoreLabel;

    private ToggleButton[] dice;
    private int[] values = new int[5];
    int rollsLeft = 3;
    int total=0;
    int turn=13;

    private int[] Face= {R.drawable.die_one, R.drawable.die_two, R.drawable.die_three, R.drawable.die_four,R.drawable.die_five,R.drawable.die_six};

    private Random ran = new Random();

    private boolean changing=false;
    private int previewPoints = 0;
    private int lastSelectedCategoryId = View.NO_ID;
    private final java.util.concurrent.atomic.AtomicBoolean rollingGate =
            new java.util.concurrent.atomic.AtomicBoolean(false);




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_full_game);

        rollButton = findViewById(R.id.rollButton);
        scoreButton = findViewById(R.id.scoreButton);
        scoreLabel = findViewById(R.id.score);
        firstRadioGroup = findViewById(R.id.firstOptionRadioGroup);
        secondRadioGroup = findViewById(R.id.secondOptionRadioGroup);

        dice = new ToggleButton[5];
        dice[0] = findViewById(R.id.die_one);
        dice[1] = findViewById(R.id.die_two);
        dice[2] = findViewById(R.id.die_three);
        dice[3] = findViewById(R.id.die_four);
        dice[4] = findViewById(R.id.die_five);

        startUp();
        setupCategoryRadios();




        rollButton.setOnClickListener(v -> {
            if (!rollingGate.compareAndSet(false, true)) return;

            try {
                if (rollsLeft == 0) { updateButtons(); return; }

                if (rollsLeft == 3) {
                    rollAll();
                    rollsLeft--;
                    rollButton.setText("Roll chosen!");
                    updateButtons();
                    return;
                }

                boolean anyChecked = false;
                for (ToggleButton d : dice) if (d.isChecked()) { anyChecked = true; break; }
                if (!anyChecked) { updateButtons(); return; }

                rollChosen();
                rollsLeft--;
                updateButtons();
            } finally {

                rollingGate.set(false);
            }
        });

        scoreButton.setOnClickListener(v -> {

            if(turn==0){
                showGameOverDialog();
                return;
            }else{
                total += previewPoints;
                scoreLabel.setText(String.valueOf(total));
                // Method : radio button is disable
                disableSelectedCategory();
                changing = true;
                try {
                    firstRadioGroup.clearCheck();
                    secondRadioGroup.clearCheck();
                } finally {
                    changing = false;
                }
                previewPoints = 0;
                lastSelectedCategoryId = View.NO_ID;
                turn--;
                //clearCategorySelectionSafely();

                if(turn==0){
                    showGameOverDialog();
                    return;
                }
                nextTurn();
            }


                });





        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void startUp(){
        //dices are shaded
        // roll button is enable and set text roll all dice
        // Score label =0
        // 2 groups are clear
        //score button is disable and blank
        // reset total,turns,rolllsLeft;
        for( int i=0; i<dice.length;i++){
            values[i]= ran.nextInt(6)+1;
            dice[i].setBackgroundResource(Face[values[i]-1]);
            dice[i].setChecked(true);
        }
        rollButton.setEnabled(true);
        rollButton.setText("Roll All Dice");
        scoreButton.setText("");
        scoreButton.setEnabled(false);
        total=0;
        turn=13;
        rollsLeft=3;
        scoreLabel.setText("0");
        previewPoints = 0;
        lastSelectedCategoryId = View.NO_ID;

        changing = true;
        try {
            firstRadioGroup.setOnCheckedChangeListener(null);
            secondRadioGroup.setOnCheckedChangeListener(null);
            firstRadioGroup.clearCheck();
            secondRadioGroup.clearCheck();
        } finally {
            changing = false;
        }

    }
    public void rollAll(){
        for(int i=0; i<dice.length;i++){
            values[i]= ran.nextInt(6)+1;
            dice[i].setBackgroundResource(Face[values[i]-1]);
            dice[i].setChecked(false);
        }

    }
    public void rollChosen(){
        for(int i=0; i< dice.length;i++){
            if(dice[i].isChecked()){
                values[i]= ran.nextInt(6)+1;
                dice[i].setBackgroundResource(Face[values[i]-1]);
                dice[i].setChecked(false);
            }
        }
    }

    private void nextTurn(){
        rollsLeft=3;
        rollButton.setEnabled(true);
        rollButton.setText("Roll All Dice");
        scoreButton.setText("");
        scoreButton.setEnabled(false);
        for(ToggleButton d: dice){
            d.setChecked(true);
        }
       changing=true;
       try{
           firstRadioGroup.clearCheck();
           secondRadioGroup.clearCheck();
       }finally {
           changing=false;
       }
    }

    private void setupCategoryRadios() {
        categorySyncListener = (group, checkedId) -> {
            if (changing) return;
            changing = true;
            try {
                if (checkedId == View.NO_ID) {
                    previewPoints = 0;
                    lastSelectedCategoryId = View.NO_ID;
//                    scoreButton.setEnabled(false);
//                    scoreButton.setText("");
                    return;
                }

                // temporarily detach the OTHER group's listener, clear it, reattach
                if (group == firstRadioGroup) {
                    secondRadioGroup.setOnCheckedChangeListener(null);
                    secondRadioGroup.clearCheck();
                    secondRadioGroup.setOnCheckedChangeListener(categorySyncListener);
                } else {
                    firstRadioGroup.setOnCheckedChangeListener(null);
                    firstRadioGroup.clearCheck();
                    firstRadioGroup.setOnCheckedChangeListener(categorySyncListener);
                }

                updateScorePreview(group, checkedId);
            } finally {
                changing = false;
                updateButtons();
            }
        };

        firstRadioGroup.setOnCheckedChangeListener(categorySyncListener);
        secondRadioGroup.setOnCheckedChangeListener(categorySyncListener);
    }

    private void updateScorePreview(RadioGroup group,int checkedID){
        int point=0;
        if(checkedID== View.NO_ID){
            scoreButton.setEnabled(false);
            scoreButton.setText("");
            return;
        }

        if(group==firstRadioGroup){
            int numID = -1;
            if (checkedID == R.id.ones)      numID = 0;
            else if (checkedID == R.id.twos) numID = 1;
            else if (checkedID == R.id.threes) numID = 2;
            else if (checkedID == R.id.fours)  numID = 3;
            else if (checkedID == R.id.fives)  numID = 4;
            else if (checkedID == R.id.sixes)  numID = 5;
            else numID = -1;
            if(numID ==-1) {
                scoreButton.setEnabled(false);
                scoreButton.setText("");
                return;
            }else {
                int appear = 0;
                for (int v : values) {
                    if (numID + 1 == v) {
                        appear++;
                    }
                }
                point = appear * (numID + 1);
            }

        }else{
            // For second group
            boolean hasThree=false;
            boolean hasFour=false;
            boolean hasTwo=false;
            int[] counts = new int[7];
            for(int v: values){
                counts[v]++;
            }
            for(int i=1; i<7;i++){
                if(counts[i]==3) hasThree=true;
                if(counts[i]==4) hasFour=true;
                if(counts[i]==2) hasTwo=true;
            }
            int numID = -1;
            if (checkedID == R.id.chance)      numID = 0;
            else if (checkedID == R.id.threeOfaKind) numID = 1;
            else if (checkedID == R.id.fourOfKind) numID = 2;
            else if (checkedID == R.id.fullHouse)  numID = 3;
            else if (checkedID == R.id.smallStraight)  numID = 4;
            else if (checkedID == R.id.largeStraight)  numID = 5;
            else if(checkedID == R.id.yahtzee) numID = 6;
            else numID = -1;
            if(numID==-1){
                scoreButton.setEnabled(false);
                scoreButton.setText("");
                return;
            }else{
                if(numID==0){
                    for(int v:values){
                        point+=v;
                    }
                }else if(numID==1){
                    if(hasThree){
                        for(int v:values){
                            point+=v;
                        }
                    }else{
                        point=0;
                    }

                }else if(numID==2){
                    if(hasFour){
                        for(int v:values){
                            point+=v;
                        }
                    }else{
                        point=0;
                    }

                }else if(numID==3){
                    //fll house : 3 of 1 number and 2 of another
                    if(hasThree && hasTwo){
                        point=25;
                    }else{
                        point=0;
                    }

                }else if(numID==4){
                    //small straight : 4 consecutive numbers
                    int[] count = new int[7];
                    for (int v : values) count[v] = 1;   // mark which faces exist

                    boolean hasSmallStraight =
                            (count[1] == 1 && count[2] == 1 && count[3] == 1 && count[4] == 1) ||
                                    (count[2] == 1 && count[3] == 1 && count[4] == 1 && count[5] == 1) ||
                                    (count[3] == 1 && count[4] == 1 && count[5] == 1 && count[6] == 1);
                    if(hasSmallStraight){
                        point=30;
                    }else{
                        point=0;
                    }
                }else if(numID==5){
                    //large Straigh:5 consecutive numbers
                    int[] count = new int[7];
                    for (int v : values) count[v] = 1;

                    boolean hasLargeStraight =
                            (count[1] == 1 && count[2] == 1 && count[3] == 1 && count[4] == 1 && count[5]==1) ||
                                    (count[2]==1 && count[3] == 1 && count[4] == 1 && count[5] == 1 && count[6] == 1);
                    if(hasLargeStraight){
                        point=40;
                    }else{
                        point=0;
                    }
                }else{
                    point=50;
                    for( int v : values){
                        if(v!=values[0]){
                            point=0;
                            break;
                        }
                    }
                }// end of else
            } // end of outer else

        }
        previewPoints=point;
        lastSelectedCategoryId = checkedID;
        boolean hasRolled = rollsLeft < 3;
        scoreButton.setEnabled(hasRolled);
        scoreButton.setText("Add " + point + " points to total");

    }
    void disableSelectedCategory() {
        int id = firstRadioGroup.getCheckedRadioButtonId();
        if (id == View.NO_ID) id = secondRadioGroup.getCheckedRadioButtonId();
        if (id == View.NO_ID) return;

        RadioButton chosen = findViewById(id);
        if (chosen == null) return;

        chosen.setEnabled(false);

        changing = true;
        try {
            firstRadioGroup.setOnCheckedChangeListener(null);
            secondRadioGroup.setOnCheckedChangeListener(null);

            firstRadioGroup.clearCheck();
            secondRadioGroup.clearCheck();
        } finally {

            firstRadioGroup.setOnCheckedChangeListener(categorySyncListener);
            secondRadioGroup.setOnCheckedChangeListener(categorySyncListener);
            changing = false;
        }
    }

    private void showGameOverDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Score = " +total)
                .setMessage("Play again?")
                .setPositiveButton("Play again", (d, w) -> {
                    total = 0;
                    turn = 13;
                    scoreLabel.setText("0");
                    startUp();
                    enableAllCategories();
                })
                .setNegativeButton("Exit", (d, w) -> finish())
                .show();
    }
    private void updateButtons() {
        boolean hasRolled = rollsLeft < 3;
        scoreButton.setEnabled(hasRolled && lastSelectedCategoryId != View.NO_ID);
        if (rollsLeft <= 0) {
            rollButton.setEnabled(false);
            rollButton.setText("Roll All Dice");
        } else {
            rollButton.setEnabled(true);
        }
    }
    private void enableAllCategories() {
        for (int i = 0; i < firstRadioGroup.getChildCount(); i++) {
            View v = firstRadioGroup.getChildAt(i);
            if (v instanceof RadioButton) v.setEnabled(true);
        }
        for (int i = 0; i < secondRadioGroup.getChildCount(); i++) {
            View v = secondRadioGroup.getChildAt(i);
            if (v instanceof RadioButton) v.setEnabled(true);
        }
    }













}// end of class