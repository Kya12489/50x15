package com.example.a50x15;

import android.annotation.SuppressLint;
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
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class MainActivity extends AppCompatActivity {
    protected ArrayList<Question> questionList = new ArrayList<Question>();

    //50:50 = 1
    //phone = 2
    //audiance = 4
    protected int joker_used = 0;

    protected Button reponse1Btn,reponse2Btn,reponse3Btn,reponse4Btn;
    protected ImageButton jokerAudienceBtn,jokerPhoneBtn,joker50Btn;
    protected TextView questionTw;

    /**
     * Genere une liste de question et l'implement dans questionList
     * @param nbQuestion nombre de question a mettre dans la liste
     */
    protected void generateListOfQuestion(int nbQuestion){

    }

    /**
     * Utilise le joker choisit par le joueur
     * @param numeroJoker le numero du joker utilisé
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    protected void useJoker(int numeroJoker){
        Log.d("joker",String.valueOf(joker_used));
        switch (numeroJoker){
            case 1 :
                disableButton(joker50Btn,getDrawable(R.drawable._0_50_used));
                break;

            case 2:
                disableButton(jokerPhoneBtn,getDrawable(R.drawable.phone_a_friend_used));
                break;

            case 4:
                disableButton(jokerAudienceBtn,getDrawable(R.drawable.ask_the_audience_used));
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

        jokerAudienceBtn = findViewById(R.id.joker_audience_btn);
        jokerPhoneBtn = findViewById(R.id.joker_phone_btn);
        joker50Btn = findViewById(R.id.joker_50_btn);
        reponse1Btn = findViewById(R.id.reponse1_btn);
        reponse2Btn = findViewById(R.id.reponse2_btn);
        reponse3Btn = findViewById(R.id.reponse3_btn);
        reponse4Btn = findViewById(R.id.reponse4_btn);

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
    }




}