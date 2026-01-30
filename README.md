# Viikko 2: Tehtävälista-sovellus

## Esittely
- **Video:** <https://youtu.be/F-4VSSdbL0w>


## MVVM
**Model-View-ViewModel** arkkitehtuurimalli jakaa sovelluksen kolmeen osaan:
**Model**:
- Data ja toimintalogiikka
**View**:
- Käyttöliittymä
**ViewModel**:
- Esityslogiikka

Malli selkeyttää sovelluksen toimintalogiikkaa, sekä helpottaa ylläpitoa ja skaalausta.
**Jetpack Compose** on deklaratiivinen käyttöliittymätyökalu, joka päivittää käyttöliittymää automaattisesti tilamuuttujien mukaan. Logiikka näiden kahden välillä onkin yhtenevä, **ViewModel** hallitsee tilaa ja **View** muuttuvaa käyttöliittymää.

## Stateflow
**Stateflow** on tilaa säilyttävä tietovirta, joka pitää tallessa uusimman tilan ja lähettää sen kuuntelijoille. Kun StateFlown arvo päivittyy ViewModelissa, Compose-näkymä kuulee muutoksen ja automaattisesti piirtää itsensä uudelleen.
Kuvittele perinteinen TV-lähetys - aina kun katsot televisiotasi, näet vain lähetyksen uusimman päivittyvän ruudun, et mitään aiemmista arvoista.

## Kuinka käytät
- Avaa projekti **Android Studiossa**   
- Käynnistä sovellus **Android Emulaattorilla** tai fyysisellä Android-laitteella
- Tai asenna saatavilla oleva **APK** suoraan laitteeseesi.