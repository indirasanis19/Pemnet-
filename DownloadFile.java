package DownloadFileGUI;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;

import javax.swing.JLabel;
import javax.swing.JTextField;

public class DownloadFile {
    public static void main(String[] args) {
        InputStream in = null;
        FileOutputStream fOut = null;
        try {
            URL remoteFile = new URL("https://youtu.be/-_YwPhNXlA4?si=RuYjq8ahr-idABmB");
            URLConnection fileStream = remoteFile.openConnection();

            fOut = new FileOutputStream("Lagu.mp3");
            in = fileStream.getInputStream();

            int data;

            while ((data = in.read()) != -1) {
                fOut.write(data);

            }
            in.close();
            fOut.close();

            System.err.println("Download Selesai!");
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

}
