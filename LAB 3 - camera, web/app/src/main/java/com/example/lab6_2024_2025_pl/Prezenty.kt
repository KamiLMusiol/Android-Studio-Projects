package com.example.lab6_2024_2025_pl

import android.content.Intent
import android.graphics.Bitmap
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.widget.Toast
import java.util.*
import android.provider.MediaStore
import java.io.ByteArrayOutputStream
import android.util.Base64
class Prezenty : AppCompatActivity() {


    private val giftList = ArrayList<String>()

    private val REQUEST_IMAGE_CAPTURE = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //WebView - kontrolka wyswietlajaca html
        val page = WebView(this)

        //wlaczenie obslugi JS
        page.settings.javaScriptEnabled=true

        //dodanie interfejsu pomiędzy Kotlinem a JS
        //this - obiekt tej klasy dostarcza metody JSInterface, activity - nazwa widoczna w JS
        page.addJavascriptInterface(this, "activity")

        //zaladowanie zawartosci kontroli WebView - pliki z katalogu assests w projekcie
        page.loadUrl("file:///android_asset/Prezenty.html")

        //wstawienie kontrolki WebView jako calej fasady aktywnosci
        setContentView(page)
    }

    @JavascriptInterface //adnotacja sygnalizujaca ze metoda bedzie dostepna z poziomu JS
    fun addPresent(namePresent: String) {
        val sth = "- " + namePresent;
        giftList.add(sth)
        Toast.makeText(this, "Dodano: $namePresent", Toast.LENGTH_SHORT).show()
    }

    @JavascriptInterface
    fun createPostcard() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

        try {
            // Uruchamiamy aparat i czekamy na wynik
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
        } catch (e: Exception) {

            Toast.makeText(this, "Brak aparatu", Toast.LENGTH_SHORT).show()
        }



    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) { //gdy juz wykorna sie startacitivity fo result
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {

            val imageBitmap = data?.extras?.get("data") as Bitmap


            val imageString = bitmapToBase64(imageBitmap)


            val intent = Intent(this, Kartka::class.java)


            val listAsString = giftList.joinToString(separator = "<br>")
            intent.putExtra("lista_prezentow", listAsString)


            intent.putExtra("zdjecie_base64", imageString)

            startActivity(intent)
        }
    }

    // obrazek na text
    private fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }
}