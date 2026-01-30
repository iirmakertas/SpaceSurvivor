package com.example.spacesurvivor;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;


import java.util.Random;

public class SpaceSurvivor extends ApplicationAdapter {
    SpriteBatch batch;
    Texture background;
    Texture spaceship;
    Texture meteor1;
    Texture meteor2;
    Texture meteor3;
    Texture health;


    int gamestate = 0;
    int score = 0;
    int scoredenemy = 0;
    int numberofenemies = 4;
    int maxhealth = 3;
    int currenthealth = 3;
    int highScore = 0;


    float velocity = 0;
    float gravity = 0.1F;
    float enemyvelocity= 2;
    float [] enemyx =new float[numberofenemies];
    float [] enemyy1 = new float [numberofenemies];
    float [] enemyy2 = new float [numberofenemies];
    float [] enemyy3 = new float [numberofenemies];
    float spaceshipx = 0;
    float spaceshipy = 0;
    float distance = 0;


    Random random;
    Circle spaceshipcircle; //Circle-çarpışmayı algılamak için etrafına görünmez çember.
    Circle[] enemycircle1;
    Circle[] enemycircle2;
    Circle[] enemycircle3;


    BitmapFont scorefont;
    BitmapFont gameoverfont;
    Preferences prefs; //Skor kaydetmek için.



//Oyun başladığında ne olacak?
@Override
public void create() {
batch = new SpriteBatch();
background = new Texture("background.png");
spaceship = new Texture("spaceship.png");
meteor1 = new Texture("meteor.png");
meteor2 = new Texture("meteor.png");
meteor3 = new Texture("meteor.png");
health = new Texture("health.png");


prefs = Gdx.app.getPreferences("SpaceSurvivorPrefs");
highScore = prefs.getInteger("highScore", 0);  // Kayıtlı skoru yüklemek.


distance = Gdx.graphics.getWidth()/2; //Meteorlar arası mesafe.

spaceshipx = Gdx.graphics.getWidth()/25;
spaceshipy= Gdx.graphics.getHeight()/2;

random = new Random();

spaceshipcircle = new Circle();
enemycircle1 = new Circle[numberofenemies];
enemycircle2 = new Circle[numberofenemies];
enemycircle3 = new Circle[numberofenemies];



for(int i=0; i<numberofenemies; i++){
    enemyy1[i]= (random.nextFloat() - 0.5f) * (Gdx.graphics.getHeight() - 200); //0-100 arasında yüzdelik değer vercek.Y için.
    enemyy2[i]= (random.nextFloat() - 0.5f) * (Gdx.graphics.getHeight() - 200);
    enemyy3[i]= (random.nextFloat() - 0.5f) * (Gdx.graphics.getHeight() - 200);
    enemyx[i]=Gdx.graphics.getWidth()-meteor1.getWidth()/2 + i*distance; //Her meteor seti kendi uzaklığına göre ayarlanacak.

    enemycircle1[i] = new Circle();
    enemycircle2[i] = new Circle();
    enemycircle3[i] = new Circle();

    scorefont = new BitmapFont();
    scorefont.setColor(Color.WHITE);
    scorefont.getData().setScale(4); //Fontumun boyutu.
    gameoverfont = new BitmapFont();
    gameoverfont.setColor(Color.RED);
    gameoverfont.getData().setScale(6);

}
    }


//Oyun devam ettiği sürece olacak şeyler.
    @Override
    public void render() {
        batch.begin();
        batch.draw(background,0,0, Gdx.graphics.getWidth(),Gdx.graphics.getHeight());
        if (gamestate == 0){  //Oyun başlamadan önce olacaklar.
            if(Gdx.input.justTouched()) {
                gamestate = 1;
            }
            batch.draw(spaceship,spaceshipx,spaceshipy,Gdx.graphics.getWidth()/20,Gdx.graphics.getHeight()/15);
            for(int i = 0; i < currenthealth; i++){
                batch.draw(health, 50 + (i * 70), Gdx.graphics.getHeight() - 100,
                    Gdx.graphics.getWidth()/30, Gdx.graphics.getHeight()/20);
            }
            scorefont.draw(batch,"Tap To Start!",Gdx.graphics.getWidth()/3,Gdx.graphics.getHeight()/2);
        }
        else if (gamestate == 1){  //Oyun devam ediyor.
            //Düşman her geçildiğinde skor bir artacak.
            if (enemyx[scoredenemy] < Gdx.graphics.getWidth()/25){
                score++;
                if (scoredenemy < numberofenemies - 1){
                    scoredenemy++;
                } else {
                    scoredenemy = 0;
                }
            }

            if (Gdx.input.justTouched()){ //Zıplama.
                velocity = -5;
            }

            //Düşman çizimi ve hareketi.
            for(int i=0; i<numberofenemies; i++){
                if (enemyx[i] < -meteor1.getWidth()/15){
                    enemyx[i] = enemyx[i] + numberofenemies * distance;
                    enemyy1[i]= (random.nextFloat() - 0.5f) * (Gdx.graphics.getHeight() - 200);
                    enemyy2[i]= (random.nextFloat() - 0.5f) * (Gdx.graphics.getHeight() - 200);
                    enemyy3[i]= (random.nextFloat() - 0.5f) * (Gdx.graphics.getHeight() - 200);
                }

                enemyx[i] = enemyx[i] - enemyvelocity;
                batch.draw(meteor1,enemyx[i],Gdx.graphics.getHeight()/2 + enemyy1[i],Gdx.graphics.getWidth()/15,Gdx.graphics.getHeight()/10);
                batch.draw(meteor2,enemyx[i],Gdx.graphics.getHeight()/2 + enemyy2[i],Gdx.graphics.getWidth()/15,Gdx.graphics.getHeight()/10);
                batch.draw(meteor3,enemyx[i],Gdx.graphics.getHeight()/2 + enemyy3[i],Gdx.graphics.getWidth()/15,Gdx.graphics.getHeight()/10);

                enemycircle1[i].set(enemyx[i]+Gdx.graphics.getWidth()/40,Gdx.graphics.getHeight()/2 + enemyy1[i]+Gdx.graphics.getHeight()/40,Gdx.graphics.getWidth()/40);
                enemycircle2[i].set(enemyx[i]+Gdx.graphics.getWidth()/40,Gdx.graphics.getHeight()/2 + enemyy2[i]+Gdx.graphics.getHeight()/40,Gdx.graphics.getWidth()/40);
                enemycircle3[i].set(enemyx[i]+Gdx.graphics.getWidth()/40,Gdx.graphics.getHeight()/2 + enemyy3[i]+Gdx.graphics.getHeight()/40,Gdx.graphics.getWidth()/40);
            }
//Spaceship hareketi.
            velocity = velocity + gravity;
            spaceshipy = spaceshipy - velocity;

//Tepe veya zemine çarpınca ölme.
            if (spaceshipy <= 0 || spaceshipy >= Gdx.graphics.getHeight()) {
                currenthealth--;
                spaceshipy = Gdx.graphics.getHeight()/2;  //Gemiyi ortaya getir. Her ölümden sonra gemi ortada başlar.
                velocity = 0;  //Her ölümden sonra hız sıfırlanır.

                if (currenthealth <= 0) {
                    if (score > highScore) {
                        highScore = score;
                        prefs.putInteger("highScore", highScore);
                        prefs.flush();  //Skoru kaydet.
                    }
                    gamestate = 2;
                }
            }

            batch.draw(spaceship,spaceshipx,spaceshipy,Gdx.graphics.getWidth()/20,Gdx.graphics.getHeight()/15);
            for(int i = 0; i < currenthealth; i++){
                batch.draw(health, 50 + (i * 70), Gdx.graphics.getHeight() - 100,
                    Gdx.graphics.getWidth()/30, Gdx.graphics.getHeight()/20);
            }
            scorefont.draw(batch,"Score: "+score,100,200);

            //Spaceship collision circle.
            spaceshipcircle.set(spaceshipx + Gdx.graphics.getWidth()/40,spaceshipy + Gdx.graphics.getHeight()/40,Gdx.graphics.getWidth()/40);

            //Düşmanla çarpışma kontrolü.
            for (int i=0; i<numberofenemies; i++){
                if(Intersector.overlaps(spaceshipcircle,enemycircle1[i]) ||
                    Intersector.overlaps(spaceshipcircle,enemycircle2[i]) ||
                    Intersector.overlaps(spaceshipcircle,enemycircle3[i])){
                    currenthealth --;
                    enemyx[i] = enemyx[i] - 500; //Oyun yeniden başlayınca meteor gelmesin.
                    if (currenthealth <= 0){
                        gamestate = 2;
                    }

                }
            }
        }
        else if (gamestate == 2){  //Oyun bitince çıkacaklar.
            batch.draw(spaceship,spaceshipx,spaceshipy,Gdx.graphics.getWidth()/20,Gdx.graphics.getHeight()/15);
            gameoverfont.draw(batch,"GAME OVER",Gdx.graphics.getWidth()/3,Gdx.graphics.getHeight()/2 + 100);
            scorefont.draw(batch,"Score: "+score,Gdx.graphics.getWidth()/3,Gdx.graphics.getHeight()/2 - 160);
            scorefont.draw(batch,"Best Score: "+highScore,Gdx.graphics.getWidth()/3,Gdx.graphics.getHeight()/2 - 220);  // ← Ekle
            scorefont.draw(batch,"Tap To Restart",Gdx.graphics.getWidth()/3,Gdx.graphics.getHeight()/2 - 420);


            if(Gdx.input.justTouched()) { //Tıklandığında oyun tekrar başlasın.
                gamestate = 1;
                spaceshipy = Gdx.graphics.getHeight()/2;

                for(int i=0; i<numberofenemies; i++){
                    enemyy1[i]= (random.nextFloat() - 0.5f) * (Gdx.graphics.getHeight() - 200);
                    enemyy2[i]= (random.nextFloat() - 0.5f) * (Gdx.graphics.getHeight() - 200);
                    enemyy3[i]= (random.nextFloat() - 0.5f) * (Gdx.graphics.getHeight() - 200);
                    enemyx[i]=Gdx.graphics.getWidth()-meteor1.getWidth()/2 + i*distance;
                }
                velocity = 0; //Oyun tekrar başlarken her şeyi sıfırla.
                score = 0;
                scoredenemy = 0;
                currenthealth = maxhealth;
            }
        }
        batch.end();
    }

}
