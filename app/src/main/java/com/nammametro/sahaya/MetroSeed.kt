package com.nammametro.sahaya

object MetroSeed {
    val stations: List<StationEntity> = buildList {
        val purple = listOf(
            "Challaghatta" to "ಚಲ್ಲಘಟ್ಟ",
            "Kengeri" to "ಕೆಂಗೇರಿ",
            "Kengeri Bus Terminal" to "ಕೆಂಗೇರಿ ಬಸ್ ಟರ್ಮಿನಲ್",
            "Pattanagere" to "ಪಟ್ಟಣಗೆರೆ",
            "Jnanabharathi" to "ಜ್ಞಾನಭಾರತಿ",
            "Rajarajeshwari Nagar" to "ರಾಜರಾಜೇಶ್ವರಿ ನಗರ",
            "Nayandahalli" to "ನಾಯಂಡಹಳ್ಳಿ",
            "Mysuru Road" to "ಮೈಸೂರು ರಸ್ತೆ",
            "Deepanjali Nagar" to "ದೀಪಾಂಜಲಿ ನಗರ",
            "Attiguppe" to "ಅತ್ತಿಗುಪ್ಪೆ",
            "Vijayanagar" to "ವಿಜಯನಗರ",
            "Hosahalli" to "ಹೊಸಹಳ್ಳಿ",
            "Magadi Road" to "ಮಾಗಡಿ ರಸ್ತೆ",
            "KSR City Railway Station" to "ಕ್ರಾಂತಿಬೀದ ಸಂಗೊಳ್ಳಿ ರಾಯಣ್ಣ ರೈಲು ನಿಲ್ದಾಣ",
            "Majestic" to "ಮೆಜೆಸ್ಟಿಕ್",
            "Sir M Visvesvaraya" to "ಸರ್ ಎಂ ವಿಶ್ವೇಶ್ವರಯ್ಯ",
            "Cubbon Park" to "ಕಬ್ಬನ್ ಪಾರ್ಕ್",
            "Vidhana Soudha" to "ವಿಧಾನ ಸೌಧ",
            "MG Road" to "ಎಂ ಜಿ ರಸ್ತೆ",
            "Trinity" to "ಟ್ರಿನಿಟಿ",
            "Halasuru" to "ಹಲಸೂರು",
            "Indiranagar" to "ಇಂದಿರಾನಗರ",
            "Swami Vivekananda Road" to "ಸ್ವಾಮಿ ವಿವೇಕಾನಂದ ರಸ್ತೆ",
            "Baiyappanahalli" to "ಬೈಯಪ್ಪನಹಳ್ಳಿ",
            "Benniganahalli" to "ಬೆನ್ನಿಗಾನಹಳ್ಳಿ",
            "KR Puram" to "ಕೆ ಆರ್ ಪುರಂ",
            "Singayyanapalya" to "ಸಿಂಗಯ್ಯನಪಾಳ್ಯ",
            "Garudacharapalya" to "ಗರುಡಾಚಾರ್ ಪಾಳ್ಯ",
            "Hoodi" to "ಹೂಡಿ",
            "Seetharampalya" to "ಸೀತಾರಾಮಪಾಳ್ಯ",
            "Kundalahalli" to "ಕುಂದಲಹಳ್ಳಿ",
            "Nallurhalli" to "ನಲ್ಲೂರುಹಳ್ಳಿ",
            "Sri Sathya Sai Hospital" to "ಶ್ರೀ ಸತ್ಯ ಸಾಯಿ ಆಸ್ಪತ್ರೆ",
            "Kadugodi Tree Park" to "ಕಾಡುಗೋಡಿ ಟ್ರೀ ಪಾರ್ಕ್",
            "Hopefarm Channasandra" to "ಹೋಪ್ ಫಾರ್ಮ್ ಚನ್ನಸಂದ್ರ",
            "Whitefield (Kadugodi)" to "ವೈಟ್‌ಫೀಲ್ಡ್ (ಕಾಡುಗೋಡಿ)"
        )
        val green = listOf(
            "Madavara" to "ಮಾದಾವರ",
            "Chikkabidarakallu" to "ಚಿಕ್ಕಬಿದರಕಲ್ಲು",
            "Manjunathanagar" to "ಮಂಜುನಾಥನಗರ",
            "Nagasandra" to "ನಾಗಸಂದ್ರ",
            "Dasarahalli" to "ದಾಸರಹಳ್ಳಿ",
            "Jalahalli" to "ಜಾಲಹಳ್ಳಿ",
            "Peenya Industry" to "ಪೀಣ್ಯ ಇಂಡಸ್ಟ್ರಿ",
            "Peenya" to "ಪೀಣ್ಯ",
            "Goraguntepalya" to "ಗೊರಗುಂಟೆಪಾಳ್ಯ",
            "Yeshwanthpur" to "ಯಶವಂತಪುರ",
            "Sandal Soap Factory" to "ಸ್ಯಾಂಡಲ್ ಸೋಪ್ ಫ್ಯಾಕ್ಟರಿ",
            "Mahalakshmi" to "ಮಹಾಲಕ್ಷ್ಮಿ",
            "Rajajinagar" to "ರಾಜಾಜಿನಗರ",
            "Kuvempu Road" to "ಕುವೆಂಪು ರಸ್ತೆ",
            "Srirampura" to "ಶ್ರೀರಾಮಪುರ",
            "Mantri Square" to "ಮಂತ್ರಿ ಸ್ಕ್ವೇರ್",
            "Majestic Green" to "ಮೆಜೆಸ್ಟಿಕ್",
            "Chickpete" to "ಚಿಕ್ಕಪೇಟೆ",
            "KR Market" to "ಕೆ ಆರ್ ಮಾರುಕಟ್ಟೆ",
            "National College" to "ನ್ಯಾಷನಲ್ ಕಾಲೇಜು",
            "Lalbagh" to "ಲಾಲ್‌ಬಾಗ್",
            "South End Circle" to "ಸೌತ್ ಎಂಡ್ ಸರ್ಕಲ್",
            "Jayanagar" to "ಜಯನಗರ",
            "Rashtreeya Vidyalaya Road" to "ರಾಷ್ಟ್ರೀಯ ವಿದ್ಯಾಲಯ ರಸ್ತೆ",
            "Banashankari" to "ಬನಶಂಕರಿ",
            "JP Nagar" to "ಜೆ ಪಿ ನಗರ",
            "Yelachenahalli" to "ಯಲಚೇನಹಳ್ಳಿ",
            "Konanakunte Cross" to "ಕೋಣನಕುಂಟೆ ಕ್ರಾಸ್",
            "Doddakallasandra" to "ದೊಡ್ಡಕಲ್ಲಸಂದ್ರ",
            "Vajarahalli" to "ವಜ್ರಹಳ್ಳಿ",
            "Thalaghattapura" to "ತಲಘಟ್ಟಪುರ",
            "Silk Institute" to "ಸಿಲ್ಕ್ ಇನ್ಸ್ಟಿಟ್ಯೂಟ್"
        )
        val yellow = listOf(
            "RV Road Yellow" to "ರಾಷ್ಟ್ರೀಯ ವಿದ್ಯಾಲಯ ರಸ್ತೆ",
            "Ragigudda" to "ರಾಗಿಗುಡ್ಡ",
            "Jayadeva Hospital" to "ಜಯದೇವ ಆಸ್ಪತ್ರೆ",
            "BTM Layout" to "ಬಿ ಟಿ ಎಂ ಲೇಔಟ್",
            "Central Silk Board" to "ಸೆಂಟ್ರಲ್ ಸಿಲ್ಕ್ ಬೋರ್ಡ್",
            "Bommanahalli" to "ಬೊಮ್ಮನಹಳ್ಳಿ",
            "Hongasandra" to "ಹೊಂಗಸಂದ್ರ",
            "Kudlu Gate" to "ಕೂಡ್ಲು ಗೇಟ್",
            "Singasandra" to "ಸಿಂಗಸಂದ್ರ",
            "Hosa Road" to "ಹೊಸ ರಸ್ತೆ",
            "Beratena Agrahara" to "ಬೆರತೇನ ಅಗ್ರಹಾರ",
            "Electronic City II" to "ಎಲೆಕ್ಟ್ರಾನಿಕ್ ಸಿಟಿ II",
            "Electronic City" to "ಎಲೆಕ್ಟ್ರಾನಿಕ್ ಸಿಟಿ",
            "Huskur Road" to "ಹುಸ್ಕೂರು ರಸ್ತೆ",
            "Hebbagodi" to "ಹೆಬ್ಬಗೋಡಿ",
            "Bommasandra" to "ಬೊಮ್ಮಸಂದ್ರ"
        )
        
        purple.forEachIndexed { index, names ->
            add(names.toStation("P${index + 1}", MetroLine.PURPLE, index, 12.91 + index * 0.002, 77.48 + index * 0.004))
        }
        green.forEachIndexed { index, names ->
            add(names.toStation("G${index + 1}", MetroLine.GREEN, index, 13.04 - index * 0.003, 77.50 + index * 0.002))
        }
        yellow.forEachIndexed { index, names ->
            add(names.toStation("Y${index + 1}", MetroLine.YELLOW, index, 12.82 - index * 0.003, 77.67 + index * 0.002))
        }
    }

    private fun Pair<String, String>.toStation(
        id: String,
        line: MetroLine,
        orderIndex: Int,
        lat: Double,
        lon: Double
    ) = StationEntity(
        id = id,
        nameEn = first,
        nameKn = second,
        line = line,
        orderIndex = orderIndex,
        latitude = lat,
        longitude = lon,
        exitGate = if (first.contains("Majestic")) "Gate 2 - KSRTC Bus Stand" else "Gate 2",
        exitPhotoPath = "assets/img/ai_exit_token_qr.png"
    )
}
