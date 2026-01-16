package com.example.lab6_2024_2025_pl

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.widget.Toast
import java.util.*

class Prezenty : AppCompatActivity() {


    private val giftList = ArrayList<String>()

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
        val intent = Intent(this, Kartka::class.java)
        val listAsString = giftList.joinToString(separator = "<br>")
        intent.putExtra("lista_prezentow", listAsString)

        startActivity(intent)
    }
}