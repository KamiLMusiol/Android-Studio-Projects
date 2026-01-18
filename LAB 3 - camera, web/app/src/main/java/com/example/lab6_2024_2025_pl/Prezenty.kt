package com.example.lab6_2024_2025_pl

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.LocationManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.widget.Toast
import java.util.*
import android.provider.MediaStore
import java.io.ByteArrayOutputStream
import android.util.Base64
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import kotlin.math.abs

class Prezenty : AppCompatActivity() {


    private val giftList = ArrayList<String>()

    private val im_capture = 1 //flaga


    // Zmienna do przechowywania tekstu z lokalizacją
    private var geoInfo = "Brak GPS"

    private lateinit var fusedLocationClient: FusedLocationProviderClient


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
        // Sprawdzamy czy mamy zgody na KAMERĘ i GPS
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            // Jeśli nie, prosimy o obie naraz
            requestPermissions(arrayOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION), 100)
        } else {
            // Jeśli mamy zgody, pobieramy dane
            pobierzLokalizacje()
            robZdjecie()
        }
    }

    // Ta funkcja uruchomi się, gdy klikniesz "Zezwól"
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            pobierzLokalizacje()
            robZdjecie()
        }
    }


    private fun pobierzLokalizacje() {
        val manager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        // Wymagane przez Androida sprawdzenie uprawnień (formalność, bo sprawdziliśmy wyżej)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            // Bierzemy ostatnią znaną pozycję z GPS lub Sieci
            val loc = manager.getLastKnownLocation(LocationManager.GPS_PROVIDER) ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

            if (loc != null) {
                // Przeliczamy (Twoja matematyka, ale uproszczona w zapisie)
                val lat = formatujWspolrzedne(loc.latitude) + if (loc.latitude >= 0) "N" else "S"
                val lon = formatujWspolrzedne(loc.longitude) + if (loc.longitude >= 0) "E" else "W"

                geoInfo = "$lat <br> $lon" // Gotowy tekst do HTML
            } else {
                geoInfo = "Ustaw punkt GPS w emulatorze!"
            }
        }
    }

    // Funkcja robiąca magię na 5.0 (Stopnie, Minuty, Sekundy, Tercje, Kwarty)
    private fun formatujWspolrzedne(coord: Double): String {
        var value = abs(coord)

        val deg = value.toInt()                 // Stopnie
        value = (value - deg) * 60
        val min = value.toInt()                 // Minuty
        value = (value - min) * 60
        val sec = value.toInt()                 // Sekundy
        value = (value - sec) * 60
        val terc = value.toInt()                // Tercje
        value = (value - terc) * 60
        val kwart = value.toInt()               // Kwarty

        return "$deg° $min' $sec'' $terc''' $kwart''''"
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) { //gdy juz wykorna sie startacitivity fo result
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == im_capture && resultCode == RESULT_OK) {

            val imageBitmap = data?.extras?.get("data") as Bitmap


            val imageString = bitmapToBase64(imageBitmap)


            val intent = Intent(this, Kartka::class.java)


            val listAsString = giftList.joinToString(separator = "<br>")
            intent.putExtra("lista_prezentow", listAsString)


            intent.putExtra("zdjecie_base64", imageString)

            intent.putExtra("nadawca_geo", geoInfo)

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


    private fun robZdjecie() {
        try {
            startActivityForResult(Intent(MediaStore.ACTION_IMAGE_CAPTURE), 1)
        } catch (e: Exception) {
            Toast.makeText(this, "Błąd aparatu", Toast.LENGTH_SHORT).show()
        }
    }




}