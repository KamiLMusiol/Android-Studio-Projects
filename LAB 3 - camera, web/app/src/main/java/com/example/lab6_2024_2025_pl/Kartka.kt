package com.example.lab6_2024_2025_pl

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.JavascriptInterface


class Kartka : AppCompatActivity() {

    private var receivedList: String? = ""

    private var receivedPhoto: String? = ""
    private var receivedLocation: String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        //WebView - kontrolka wyswietlajaca html
        val page = WebView(this)
        receivedList = intent.getStringExtra("lista_prezentow")
        receivedPhoto = intent.getStringExtra("zdjecie_base64") // Odbiór zdjęcia
        receivedLocation = intent.getStringExtra("nadawca_geo")
        //wlaczenie obslugi JS
        page.settings.javaScriptEnabled=true

        //dodanie interfejsu pomiędzy Kotlinem a JS
        //this - obiekt tej klasy dostarcza metody JSInterface, activity - nazwa widoczna w JS
        page.addJavascriptInterface(this, "activity")

        //zaladowanie zawartosci kontroli WebView - pliki z katalogu assests w projekcie
        page.loadUrl("file:///android_asset/Kartka.html")

        //wstawienie kontrolki WebView jako calej fasady aktywnosci
        setContentView(page)


    }

    @JavascriptInterface
    fun getWishes(): String {
        return receivedList ?: "Brak prezentów"
    }


    @JavascriptInterface
    fun getPhotoData(): String {
        return receivedPhoto ?: ""
    }

    @JavascriptInterface
    fun getSenderLocation(): String {
        return receivedLocation ?: ""
    }
}