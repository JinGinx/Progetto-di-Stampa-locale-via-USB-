# Progetto A15 - Stampa USB da smartphone

Mini-app diagnostica Android: collegando una stampante via cavo USB OTG legge modello, VID/PID, interfacce, endpoint e stringhe dichiarate, per stabilire con certezza linguaggio e possibilità di stampa (PCL, SPL, ESC/POS, altro).

## Primo passo
1. Luigi crea una repository vuota sotto JinGinx, nome consigliato: `progetto-a15-stampa-usb`.
2. Muse scrive i file del progetto con approvazione.
3. Compilazione APK tramite GitHub Actions o strumento Android da smartphone.
4. Prova sul telefono con stampante Samsung Xpress e HP, foto/screenshot del risultato diagnostico.

## Sicurezza
La mini-app diagnostica legge solo descrittori USB e chiede il permesso Android per il dispositivo. Non invia dati di stampa finché modello e linguaggio non sono verificati.
