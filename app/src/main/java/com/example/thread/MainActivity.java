package com.example.thread;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TableRow;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;

public class MainActivity extends AppCompatActivity {
    TableRow tableRow;
    Button loadButton;
    Bitmap image;

    Handler handler = new Handler(Looper.myLooper()){
        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);
            int num = (int) msg.obj;
            if (msg.arg1 == 1) {
                ((ImageView)tableRow.getChildAt(num)).setImageBitmap(image);
            } else{
                Toast.makeText(tableRow.getContext(),
                        "Проблемы с соединением",
                        Toast.LENGTH_LONG).show();
            }
        }
    };
    String [] addresses ={"https://www.fonstola.ru/pic/202003/1920x1080/fonstola.ru_376107.jpg",
            "https://science.nasa.gov/wp-content/uploads/2023/07/31707975127-d2f019f60f-o.jpg",
            "https://i.etsystatic.com/24419106/r/il/e571b0/2440722344/il_1588xN.2440722344_gi2c.jpg"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tableRow = findViewById(R.id.table_image);
        loadButton = findViewById(R.id.load_button);

        loadButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ImageLoader imageLoader = new ImageLoader(handler);
                imageLoader.start();
            }
        });
    }

    class ImageLoader extends Thread {
        Handler handler;
        public ImageLoader(Handler handler) {
            this.handler = handler;
        }

        @Override
        public void run() {
            for (int i = 0; i < addresses.length; i++) {
                Message message = new Message();
                try {
                    URL imageAddress = new URL(addresses[i]);
                    image = BitmapFactory.decodeStream(imageAddress.openStream());
                    message.arg1 = 1;//флажок, всё скачалось хорошо
                    message.obj = i;
                } catch (MalformedURLException e) {
                    message.arg1 = 0; //флажок, неверный адрес
                } catch (IOException e) {
                    message.arg1 = -1; //флажок, открыть поток не получилось (сбой сети)
                } finally {
                    handler.sendMessage(message);
                }
            }
        }

    }
}













