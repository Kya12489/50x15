package com.example.a50x15;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.res.XmlResourceParser;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.media.metrics.Event;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.androidplot.pie.PieChart;
import com.androidplot.pie.PieRenderer;
import com.androidplot.pie.Segment;
import com.androidplot.pie.SegmentFormatter;
import com.androidplot.util.PixelUtils;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Random;

public class MainActivity extends AppCompatActivity {
    protected Question currentQuestion = null;
    protected List<Question> questions;

    //50:50 = 1
    //phone = 2
    //audiance = 4
    protected int joker_used = 0;
    protected int numQuestions = 0;

    protected Button reponse1Btn,reponse2Btn,reponse3Btn,reponse4Btn;
    protected ImageButton jokerAudienceBtn,jokerPhoneBtn,joker50Btn;
    protected TextView questionTw;

    /**
     * Genere une liste de question et l'implement dans questionList
     * @param documentId nombre de question a mettre dans la liste
     */
    protected List<Question> parse(int documentId){
        List<Question> toReturn = new ArrayList<Question>();
        Question currentElement = null;

        try (XmlResourceParser xmlParser = getResources().getXml(documentId)) {
            int eventType = xmlParser.getEventType();
            String tagName = xmlParser.getName();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                tagName = xmlParser.getName();

                if (eventType == XmlPullParser.START_TAG){
                    if(Objects.equals(tagName, "question")){
                        currentElement = new Question();
                    } else if (Objects.equals(tagName, "text") && currentElement != null) {
                        currentElement.setText(xmlParser.nextText());

                    } else if (Objects.equals(tagName, "option") && currentElement != null) {
                        String optionPosition = xmlParser.getAttributeValue(null,"number");
                        String optionCorrect = xmlParser.getAttributeValue(null,"correct");
                        String optionText = xmlParser.nextText();

                        currentElement.addOption(optionText,Integer.parseInt(optionPosition),Boolean.parseBoolean(optionCorrect));
                    }
                }else if(Objects.equals(tagName,"question")&& eventType == XmlPullParser.END_TAG){
                    toReturn.add(currentElement);
                    currentElement = null;
                }

                eventType = xmlParser.next();
            }
        } catch (XmlPullParserException | IOException e) {
            throw new RuntimeException(e);
        }

        return toReturn;
    }

    /**
     * Utilise le joker choisit par le joueur
     * @param numeroJoker le numero du joker utilisé
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    protected void useJoker(int numeroJoker){
        switch (numeroJoker){
            case 1 :
                disableButton(joker50Btn,getDrawable(R.drawable._0_50_used));
                joker50_50();
                break;

            case 2:
                disableButton(jokerPhoneBtn,getDrawable(R.drawable.phone_a_friend_used));
                jokerPhoneCall();
                break;

            case 4:
                disableButton(jokerAudienceBtn,getDrawable(R.drawable.ask_the_audience_used));
                jokerAudience();
                break;

            default:
                break;
        }
        joker_used+=numeroJoker;
    }

    /**
     * verifie si le joker n'est pas deja utilisé
     * @param numeroJoker le numero du joker a verifier
     * @return  true si le joker n'est pas encore utilisé, false sinon
     */
    protected boolean checkJoker(int numeroJoker){
        // N'accepte que les masques de jokers valides (1 = 50:50, 2 = phone, 4 = audience)
        if (numeroJoker != 1 && numeroJoker != 2 && numeroJoker != 4) {
            return false;
        }

        return (joker_used & numeroJoker) == 0;
    }

    /**
     * Désactiver un bouton
     * @param btn bouton a désactiver
     */
    protected void disableButton(Button btn){
        btn.setEnabled(false);
    }

    /**
     * Désactiver un Image bouton
     * @param btn Imagebouton a désactiver
     */
    protected void disableButton(ImageButton btn){
        btn.setEnabled(false);    }

    /**
     * Désactiver un Image bouton et remplace l'image
     * @param btn Imagebouton a désactiver
     * @param imagePressed image apres avoir cliquer sur le bouton
     */
    protected void disableButton(ImageButton btn, Drawable imagePressed){
        btn.setImageDrawable(imagePressed);
        disableButton(btn);
    }

    /**
     * Met a jour l'affiche pour que la question et les options soit visible
     * @param question question à afficher
     */
    protected void update(Question question){
        questionTw.setText(question.getText());

        reponse1Btn.setEnabled(true);
        reponse2Btn.setEnabled(true);
        reponse3Btn.setEnabled(true);
        reponse4Btn.setEnabled(true);

        reponse1Btn.setText(question.getOption(0));
        reponse2Btn.setText(question.getOption(1));
        reponse3Btn.setText(question.getOption(2));
        reponse4Btn.setText(question.getOption(3));
    }

    /**
     * Demarre le jeu en mettant toute les donner a 0
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    protected void startGame(){
        numQuestions = 0;
        joker_used = 0;
        questions = parse(R.xml.questions);
        if (questions.isEmpty()) {
            return;
        }

        joker50Btn.setImageDrawable(getDrawable(R.drawable._0_50));
        jokerAudienceBtn.setImageDrawable(getDrawable(R.drawable.ask_the_audience));
        jokerPhoneBtn.setImageDrawable(getDrawable(R.drawable.phone_a_friend));

        joker50Btn.setEnabled(true);
        jokerAudienceBtn.setEnabled(true);
        jokerPhoneBtn.setEnabled(true);
        questions.remove(nextQuestion(questions));
    }

    /**
     * Affiche un alert dialog de chargement pour passer a la prochaine question
     * @return alertdialog a afficher
     */
    protected AlertDialog loadingQuestion(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder
                .setTitle("The answer was correct")
                .setMessage("Loading the question n°"+numQuestions);
        builder.setCancelable(false);
        return builder.create();
    }

    /**
     * affiche un alert dialog qui indique au joueur qu'il a gagner les millions et demande s'il souahite rejouer ou quitté
     */
    protected  void win(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder
                .setTitle("You Won 50 Millions of euros")
                .setMessage("Choose your option")
                .setNegativeButton("Exit", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finishAffinity();
                        System.exit(0);
                    }
                })
                .setPositiveButton("Try again", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        startGame();
                    }
                });
        builder.setCancelable(false);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    /**
     * Affiche un alertdialog indiquant que le joueur a perdu et propose de recomencer ou de quitté
     */
    protected void lost(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder
                .setTitle("You Lost the question n°"+numQuestions)
                .setMessage("Choose your option")
                .setNegativeButton("Exit", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finishAffinity();
                        System.exit(0);
                    }
                })
                .setPositiveButton("Try again", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        startGame();
                    }
                });
        builder.setCancelable(false);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    /**
     * Verifie si la reponse position est correcte et applique les resultat en fonction
     * @param position
     */
    protected  void answerBtnPressed(int position){
        if(numQuestions>=15 && currentQuestion.isCorrect(position)){
            win();
        }else {
            if (currentQuestion.isCorrect(position)){
                AlertDialog loading =loadingQuestion();
                loading.show();
                nextQuestion(questions);
                loading.cancel();
            }else {
                lost();
            }
        }
    }

    /**
     * Fonction permettant d'afficher le resultat du joker 50:50 avec une AlertDialog
     */
    protected void joker50_50(){
        List<Integer> invalidOptions = new ArrayList<Integer>() ;
        for (int i=0;i<4;i++){

            if (!currentQuestion.isCorrect(i)){
                invalidOptions.add(i);
            }
        }

        for (int i=0;i<2;i++){
            int randomOptionIndex = (int) (Math.random() * invalidOptions.size());
            switch (invalidOptions.get(randomOptionIndex)){
                case 0:
                    disableButton(reponse1Btn);
                    reponse1Btn.setText("");
                    break;
                case 1:
                    disableButton(reponse2Btn);
                    reponse2Btn.setText("");
                    break;
                case 2:
                    disableButton(reponse3Btn);
                    reponse3Btn.setText("");
                    break;
                case 3:
                    disableButton(reponse4Btn);
                    reponse4Btn.setText("");
                    break;
                default:
                    break;
            }
            invalidOptions.remove(randomOptionIndex);
        }
    }
    /**
     * Fonction permettant d'afficher le resultat du joker Call a friend avec une AlertDialog
     */
    protected void jokerPhoneCall(){
        List<Integer> optionValues = new ArrayList<>();
        int  correctPosition = -1;
        int unitDistribue = 0;
        for (int i=0;i<4;i++){
            if (currentQuestion.isCorrect(i)){
                optionValues.add(30);
                unitDistribue+=30;
                correctPosition = i;
            }else{
                optionValues.add(10);
                unitDistribue+=10;
            }
        }

        while (unitDistribue<100){
            int randomIndex = (int) (Math.random() * optionValues.size());
            optionValues.set(randomIndex, optionValues.get(randomIndex) + 10);
            unitDistribue += 10;
        }

        AlertDialog.Builder phoneCallAlert = new AlertDialog.Builder(this);
        phoneCallAlert.setTitle("Joker Phone Call");
        if (optionValues.get(correctPosition)>=80){
            phoneCallAlert.setMessage("Je suis sur que la bonne réponse est "+(correctPosition+1));
        }else if(optionValues.get(correctPosition)>=50){
            phoneCallAlert.setMessage("Je pense, mais je ne suis pas sur que la réponse soit  "+(correctPosition+1));
        }else if (optionValues.get(correctPosition)>=30){
            phoneCallAlert.setMessage("La réponse "+(correctPosition+1)+" me semble correct");
        }else{
            phoneCallAlert.setMessage("Je pense que je vais reprendre l'école");
        }

        phoneCallAlert.setPositiveButton("Close", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        phoneCallAlert.setCancelable(false);
        phoneCallAlert.create().show();
    }

    /**
     * Renvoi true si le boutton correspondant a la position de l'option est Activer, false sinon
     * @param positionOption
     * @return
     */
    protected boolean optionEnabled(int positionOption){
        if(positionOption==0){
            return reponse1Btn.isEnabled();
        }else if(positionOption==1){
            return reponse2Btn.isEnabled();
        }else if(positionOption==2){
            return reponse3Btn.isEnabled();
        }
        else if(positionOption==3){
            return reponse4Btn.isEnabled();
        }
        return false;
    }
    /**
     * Fonction permettant d'afficher le resultat du joker Audience avec une AlertDialog
     */
    protected void jokerAudience(){
        List<Integer> optionValues = new ArrayList<>();
        List<Integer> enabledOptions= new ArrayList<>();
        int unitDistribue = 0;

        for (int i = 0; i < 4; i++) {
            if (optionEnabled(i)) {
                enabledOptions.add(i);
                if (currentQuestion.isCorrect(i)) {
                    optionValues.add(20);
                    unitDistribue += 20;
                } else {
                    optionValues.add(10);
                    unitDistribue += 10;
                }
            }
        }

        if (optionValues.isEmpty()) {
            return;
        }

        while (unitDistribue < 100) {
            int randomIndex = (int) (Math.random() * optionValues.size());
            optionValues.set(randomIndex, optionValues.get(randomIndex) + 10);
            unitDistribue += 10;
        }
        PieChart audienceStats = new PieChart(this, "Audience");
        audienceStats.getBackgroundPaint().setColor(Color.TRANSPARENT);
        audienceStats.getTitle().setVisible(false);

        int[] colors = {
                Color.parseColor("#AAAAAA"),
                Color.parseColor("#00FF00"),
                Color.parseColor("#0000FF"),
                Color.parseColor("#FF0000")
        };

        for (int j = 0; j < optionValues.size(); j++) {
            int optionIndex = enabledOptions.get(j);
            int percent = optionValues.get(j);

            Segment segment = new Segment("Option " + (optionIndex + 1) , percent);
            SegmentFormatter formatter = new SegmentFormatter(colors[optionIndex], Color.BLACK);
            formatter.getLabelPaint().setColor(Color.BLACK);
            formatter.getLabelPaint().setTextSize(PixelUtils.spToPix(14));

            audienceStats.addSegment(segment, formatter);
        }

        PieRenderer renderer = audienceStats.getRenderer(PieRenderer.class);
        if (renderer != null) {
            renderer.setDonutSize(0.5f, PieRenderer.DonutMode.PERCENT);
        }

        AlertDialog.Builder audienceDialog = new AlertDialog.Builder(this);
        audienceDialog.setTitle("Joker Audience");
        audienceDialog.setView(audienceStats);
        audienceDialog.setPositiveButton("Close", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        audienceDialog.setCancelable(false);
        audienceDialog.create().show();
    }

    /**
     * Renvoi une question aléatoire provenant de la questionsList
     * @param questionsList liste de question
     * @return
     */
    protected int nextQuestion(List<Question> questionsList){

        int randomQuestions = (int) (Math.random() * questionsList.size());

        currentQuestion = questionsList.get(randomQuestions);
        numQuestions++;
        update(currentQuestion);

        return randomQuestions;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        questionTw = findViewById(R.id.question_tw);
        jokerAudienceBtn = findViewById(R.id.joker_audience_btn);
        jokerPhoneBtn = findViewById(R.id.joker_phone_btn);
        joker50Btn = findViewById(R.id.joker_50_btn);
        reponse1Btn = findViewById(R.id.reponse1_btn);
        reponse2Btn = findViewById(R.id.reponse2_btn);
        reponse3Btn = findViewById(R.id.reponse3_btn);
        reponse4Btn = findViewById(R.id.reponse4_btn);

        reponse1Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                answerBtnPressed(0);
            }
        });

        reponse2Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                answerBtnPressed(1);
            }
        });

        reponse3Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                answerBtnPressed(2);
            }
        });

        reponse4Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                answerBtnPressed(3);
            }
        });

        joker50Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkJoker(1)){
                    useJoker(1);
                }
            }
        });

        jokerPhoneBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkJoker(2)){
                    useJoker(2);
                }
            }
        });

        jokerAudienceBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkJoker(4)){
                    useJoker(4);
                }
            }
        });

        startGame();
    }
}