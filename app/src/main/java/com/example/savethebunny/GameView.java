package com.example.savethebunny;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Handler;
import android.view.Display;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Iterator;

public class GameView extends View {

    private final Bitmap background;
    private final Bitmap ground;
    private final Bitmap rabbit;
    private final Rect rectBackground;
    private final Rect rectGround;
    private final Context context;
    private final Handler handler;
    private static final long UPDATE_MILLIS = 30L;
    private final Runnable runnable;
    private final Paint textPaint = new Paint();
    private final Paint healthPaint = new Paint();
    private static final float TEXT_SIZE = 120f;
    private int points = 0;
    private int life = 3;
    static int dWidth, dHeight;
    private float rabbitX, rabbitY;
    private float oldX;
    private float oldRabbitX;
    private final ArrayList<Spike> spikes = new ArrayList<>();
    private final ArrayList<Explosion> explosions = new ArrayList<>();

    public GameView(Context context) {
        super(context);
        this.context = context;

        background = BitmapFactory.decodeResource(getResources(), R.drawable.background);
        ground = BitmapFactory.decodeResource(getResources(), R.drawable.ground);
        rabbit = BitmapFactory.decodeResource(getResources(), R.drawable.rabbit);

        Display display = ((Activity) getContext()).getWindowManager().getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        dWidth = size.x;
        dHeight = size.y;

        rectBackground = new Rect(0, 0, dWidth, dHeight);
        rectGround = new Rect(0, dHeight - ground.getHeight(), dWidth, dHeight);

        handler = new Handler();
        runnable = this::invalidate;

        textPaint.setColor(Color.rgb(255, 165, 0));
        textPaint.setTextSize(TEXT_SIZE);
        textPaint.setTextAlign(Paint.Align.LEFT);
        // textPaint.setTypeface(ResourcesCompat.getFont(context, R.font.kenney_blocks));

        healthPaint.setColor(Color.GREEN);

        rabbitX = dWidth / 2f - rabbit.getWidth() / 2f;
        rabbitY = dHeight - ground.getHeight() - rabbit.getHeight();

        for (int i = 0; i < 3; i++) {
            spikes.add(new Spike(context));
        }
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        canvas.drawBitmap(background, null, rectBackground, null);
        canvas.drawBitmap(ground, null, rectGround, null);
        canvas.drawBitmap(rabbit, rabbitX, rabbitY, null);

        // Spikes
        for (Spike spike : spikes) {
            canvas.drawBitmap(spike.getSpike(spike.spikeFrame),
                    spike.spikeX, spike.spikeY, null);
            spike.spikeFrame = (spike.spikeFrame + 1) % 3;
            spike.spikeY += spike.spikeVelocity;

            if (spike.spikeY + spike.getSpikeHeight() >= dHeight - ground.getHeight()) {
                points += 10;
                Explosion explosion = new Explosion(context);
                explosion.explosionX = spike.spikeX;
                explosion.explosionY = spike.spikeY;
                explosions.add(explosion);
                spike.resetPosition();
            }
        }

        // Collisions
        for (Spike spike : spikes) {
            boolean hitX = spike.spikeX + spike.getSpikeWidth() >= rabbitX
                    && spike.spikeX <= rabbitX + rabbit.getWidth();
            boolean hitY = spike.spikeY + spike.getSpikeWidth() >= rabbitY
                    && spike.spikeY + spike.getSpikeWidth() <= rabbitY + rabbit.getHeight();
            if (hitX && hitY) {
                life--;
                spike.resetPosition();
                if (life == 0) {
                    Intent intent = new Intent(context, GameOver.class);
                    intent.putExtra("points", points);
                    context.startActivity(intent);
                    ((Activity) context).finish();
                    return;
                }
            }
        }

        // Explosions
        Iterator<Explosion> it = explosions.iterator();
        while (it.hasNext()) {
            Explosion explosion = it.next();
            canvas.drawBitmap(explosion.getExplosion(explosion.explosionFrame),
                    explosion.explosionX, explosion.explosionY, null);
            explosion.explosionFrame++;
            if (explosion.explosionFrame > 3) {
                it.remove();
            }
        }

        // Health bar
        if (life == 2) {
            healthPaint.setColor(Color.YELLOW);
        } else if (life == 1) {
            healthPaint.setColor(Color.RED);
        } else {
            healthPaint.setColor(Color.GREEN);
        }

        canvas.drawRect(
                dWidth - 200f,
                30f,
                dWidth - 200f + 60f * life,
                80f,
                healthPaint
        );

        canvas.drawText(String.valueOf(points), 20f, TEXT_SIZE, textPaint);

        handler.postDelayed(runnable, UPDATE_MILLIS);
    }

    @Override
    public boolean onTouchEvent(@NonNull MotionEvent event) {
        float touchX = event.getX();
        float touchY = event.getY();

        if (touchY >= rabbitY) {
            int action = event.getAction();
            if (action == MotionEvent.ACTION_DOWN) {
                oldX = touchX;
                oldRabbitX = rabbitX;
                performClick(); // for accessibility
            } else if (action == MotionEvent.ACTION_MOVE) {
                float shift = oldX - touchX;
                float newRabbitX = oldRabbitX - shift;
                if (newRabbitX <= 0f) {
                    rabbitX = 0f;
                } else if (newRabbitX >= dWidth - rabbit.getWidth()) {
                    rabbitX = dWidth - rabbit.getWidth();
                } else {
                    rabbitX = newRabbitX;
                }
            }
        }
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}