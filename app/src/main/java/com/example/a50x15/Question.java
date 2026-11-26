package com.example.a50x15;

public class Question {
    private String text;
    private String[] options;
    private boolean[] available;
    private int correct;


    public Question(){
        this.options= new String[4];
        this.available=new boolean[4];
    }

    void setText(String text){this.text = text;}

    String getText(){return this.text;}

    void addOption(String text, int position, boolean correct){
        this.options[position] = text;
        this.available[position]=true;
        if (correct)
            this.correct = position;
    }

    public String getOption(int position){ return options[position];}
    public boolean isAvailable(int position){ return available[position];}
    public void invalidate(int option){this.available[option]=false;}

    public int availableOptions(){
        int count =0;
        for (boolean b: available){
            if (b)
                count ++;
        }
        return count;
    }

    public boolean isCorrect(int position) {return position==correct;}


}
