package com.example.data

object SeedCatalog {
    val CATEGORIES = listOf(
        "ลูกทุ่ง",
        "หมอลำ",
        "สตริง",
        "เพื่อชีวิต",
        "ป๊อป",
        "ร็อก",
        "แจ๊ส",
        "สากล",
        "ไฟล์นำเข้า"
    )

    fun buildInitialSongs(): List<SongEntity> = listOf(
        SongEntity(
            code = "CJ-101",
            title = "คืนทองกลางเวที",
            artist = "ช่างโจ (Demo Synth)",
            category = "ลูกทุ่ง",
            durationSec = 198,
            bpm = 96,
            musicalKey = "G",
            coverVariant = 0,
            isFavorite = true,
            isDemo = true,
            playCount = 142,
            lyrics = """
                0|♪ ดนตรีนำ — คืนทองกลางเวที ♪
                8|แสงไฟส่องกลางเวทีทองคืนนี้
                16|เสียงเพลงลูกทุ่งยังดังก้องในใจ
                24|ส่งคำร้องหวานผ่านไมค์ให้ทุกคน
                32|อบอุ่นทุกถ้อยคำที่ขับขานไป
                42|จับมือกันไว้ในค่ำคืนแห่งเสียงเพลง
                50|เติมความสุขให้เต็มห้องคาราโอเกะ
                60|♪ ท่อนฮุก ♪
                64|ช่างโจเปิดเวทีให้ใจได้โบยบิน
                74|ร้องดังๆ ให้คืนนี้ไม่มีเหงา
                84|เสียงดนตรีโอบกอดความฝันของเรา
                96|ตราบใดที่ยังร้องเพลงด้วยกัน
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-102",
            title = "สาวอีสานจังหวะม่วน",
            artist = "หมอลำซิ่งสตูดิโอ (Demo)",
            category = "หมอลำ",
            durationSec = 205,
            bpm = 132,
            musicalKey = "Am",
            coverVariant = 1,
            isFavorite = true,
            isDemo = true,
            playCount = 218,
            lyrics = """
                0|♪ เสียงพิณ เสียงแคน ม่วนๆ ♪
                7|มาเด้อพี่น้องมาม่วนนำกันคืนนี้
                14|จังหวะหมอลำซิ่งปลุกไฟให้ลุกโชน
                22|โยกย้ายส่ายเอวตามเสียงเบสกระหึ่ม
                30|เวทีนี้อุ่นหนาฝาคั่งด้วยรอยยิ้ม
                40|♪ ท่อนลำซิ่ง ♪
                45|โอ้ละน้อ... มาม่วนกันเด้อหมู่เฮา
                54|ลืมความเศร้าวางไว้ข้างหลังเวที
                64|ขอเพียงมีไมค์คู่ใจในคืนนี้
                76|ร้องให้สุดเสียง ช่างโจโจ้โกโกบา!
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-103",
            title = "แสงนีออนคืนกรุงเทพ",
            artist = "Midnight Band (Demo)",
            category = "สตริง",
            durationSec = 214,
            bpm = 108,
            musicalKey = "C",
            coverVariant = 2,
            isFavorite = true,
            isDemo = true,
            playCount = 186,
            lyrics = """
                0|♪ อินโทรซินธ์ — แสงนีออนคืนกรุงเทพ ♪
                10|เมืองใหญ่ไม่เคยหลับใหลใต้แสงไฟม่วง
                20|ผู้คนเดินผ่านไปพร้อมท่วงทำนองเดิม
                30|แต่เสียงเพลงของเธอทำให้เวลาหยุดลง
                40|ทุกโน้ตที่ร้องไปเหมือนพาใจลอยไกล
                52|♪ ท่อนฮุก ♪
                58|คืนนี้ขอร้องเพลงนี้ส่งให้ดาว
                68|ให้เสียงสะท้อนก้องทั่วท้องฟ้า
                80|แม้พรุ่งนี้จะเริ่มต้นใหม่อีกครา
                92|เก็บความทรงจำไว้ในบทเพลงของเรา
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-104",
            title = "ตำนานพเนจร",
            artist = "วงภูผา (Demo)",
            category = "เพื่อชีวิต",
            durationSec = 240,
            bpm = 88,
            musicalKey = "Em",
            coverVariant = 0,
            isDemo = true,
            playCount = 134,
            lyrics = """
                0|♪ กีตาร์โปร่งนำทาง ♪
                10|เดินผ่านทางฝุ่นแดงมาไกลแสนไกล
                22|เป้ใบเก่ากับความฝันที่ยังไม่จาง
                34|เหน็ดเหนื่อยเมื่อไหร่ยังมีเสียงเพลงปลอบใจ
                46|เพื่อนเก่าล้อมวงกันใต้แสงจันทร์
                58|♪ ท่อนฮุก ♪
                64|คนพเนจรไม่เคยยอมแพ้โชคชะตา
                76|ร้องเพลงเพื่อชีวิตให้โลกได้ฟัง
                88|ก้าวต่อไปด้วยศรัทธาและพลัง
                102|จนกว่าจะถึงฝั่งฝันที่ตั้งใจ
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-105",
            title = "จังหวะหัวใจป๊อปสตาร์",
            artist = "Velvet Pop (Demo)",
            category = "ป๊อป",
            durationSec = 189,
            bpm = 118,
            musicalKey = "F",
            coverVariant = 2,
            isFavorite = true,
            isDemo = true,
            playCount = 165,
            lyrics = """
                0|♪ บีทป๊อปสดใส ♪
                8|แค่เพียงเธอยิ้มโลกทั้งใบก็เปลี่ยนสี
                16|จังหวะหัวใจเต้นแรงขึ้นทุกนาที
                24|ส่งสัญญาณรักผ่านเสียงดนตรีนี้
                32|เปิดไฟสว่างให้หัวใจได้เต้นรำ
                42|♪ ท่อนฮุก ♪
                48|โอ้... เต้นไปด้วยกันใต้แสงดาวสีทอง
                58|ร้องพร้อมกันในห้องแห่งความสุข
                68|ทุกวินาทีมีแต่เธอและเสียงเพลง
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-106",
            title = "พายุร็อกกลางราตรี",
            artist = "Iron Echo (Demo)",
            category = "ร็อก",
            durationSec = 226,
            bpm = 140,
            musicalKey = "D",
            coverVariant = 2,
            isDemo = true,
            playCount = 152,
            lyrics = """
                0|♪ กลองและเบสเปิดพลัง ♪
                8|เสียงกีตาร์คำรามผ่านม่านราตรี
                16|ปลดปล่อยทุกความรู้สึกที่เก็บไว้
                24|ยกมือขึ้นสูงรับแรงสั่นสะเทือน
                34|นี่คือเวลาของหัวใจที่ไม่ยอมเงียบ
                44|♪ ท่อนฮุก ♪
                50|ตะโกนออกมาให้สุดแรงที่มี
                62|พายุร็อกจะพัดพาความลังเลไป
                74|ยืนหยัดมั่นคงใต้แสงสปอตไลท์
                88|เราคือพลังเสียงของค่ำคืนนี้!
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-107",
            title = "คาเฟ่แจ๊สยามดึก",
            artist = "Gold Note Trio (Demo)",
            category = "แจ๊ส",
            durationSec = 232,
            bpm = 82,
            musicalKey = "Bb",
            coverVariant = 0,
            isDemo = true,
            playCount = 91,
            lyrics = """
                0|♪ เปียโนนุ่มๆ และจังหวะสวิง ♪
                12|กลิ่นกาแฟหอมกรุ่นคู่แสงไฟสลัว
                24|เมโลดี้แจ๊สล่องลอยเบาๆ ในห้อง
                36|ปล่อยใจให้พักจากเรื่องราวทั้งวัน
                48|จิบเวลาแห่งความสงบในคืนแสนหวาน
                60|♪ ท่อนฮุก ♪
                66|นุ่มนวลเหมือนเสียงซาวด์จากแผ่นไวนิล
                78|ทุกตัวโน้ตโอบล้อมใจอย่างอ่อนโยน
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-108",
            title = "Midnight Spotlight",
            artist = "Aura Stage (Demo)",
            category = "สากล",
            durationSec = 210,
            bpm = 112,
            musicalKey = "A",
            coverVariant = 1,
            isFavorite = true,
            isDemo = true,
            playCount = 179,
            lyrics = """
                0|♪ Instrumental Intro — Midnight Spotlight ♪
                10|Step into the golden light tonight
                20|Every shadow fades into the groove
                30|Hear the velvet bassline softly rise
                40|All we need is rhythm and the mic
                52|♪ Chorus ♪
                58|Sing it louder under purple skies
                68|Let the echo carry every dream
                80|Hands up high until the morning shines
                92|We are golden in the spotlight gleam
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-109",
            title = "มนต์รักลำโขง",
            artist = "หนุ่มเสียงทอง (Demo)",
            category = "ลูกทุ่ง",
            durationSec = 218,
            bpm = 92,
            musicalKey = "G",
            coverVariant = 0,
            isDemo = true,
            playCount = 128,
            lyrics = """
                0|♪ เสียงคลื่นริมโขงยามเย็น ♪
                10|อาทิตย์ลับขอบฟ้าแสงสีทองทาบลำน้ำ
                20|คิดถึงคำสัญญาที่เราเคยให้กันไว้
                30|ลมพัดเบาๆ พาเสียงเพลงลอยข้ามฝั่ง
                42|♪ ท่อนฮุก ♪
                48|ฝากใจไว้กับมนต์รักริมโขงแห่งนี้
                60|นานเพียงใดหัวใจยังเฝ้ารอเธอ
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-110",
            title = "เต้ยม่วนหน้าฮ้าน",
            artist = "อีสานแดนซ์ทีม (Demo)",
            category = "หมอลำ",
            durationSec = 195,
            bpm = 138,
            musicalKey = "Dm",
            coverVariant = 1,
            isDemo = true,
            playCount = 197,
            lyrics = """
                0|♪ จังหวะเต้ยซิ่ง หน้าฮ้าน ♪
                8|หน้าฮ้านคืนนี้ไฟแสงสีตระการตา
                16|ใครอยากสนุกขยับเข้ามาหน้าเวที
                24|เสียงพิณดีดเร่งจังหวะให้ใจเต้น
                34|♪ ท่อนฮุก ♪
                40|เต้ยให้มันส์ ม่วนชื่นกันทุกโต๊ะ
                52|ยกแก้วรอยยิ้มเชียร์เสียงเพลงด้วยกัน
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-111",
            title = "ดาวเหนือยังส่องทาง",
            artist = "Skyline Strings (Demo)",
            category = "สตริง",
            durationSec = 222,
            bpm = 98,
            musicalKey = "E",
            coverVariant = 2,
            isDemo = true,
            playCount = 112,
            lyrics = """
                0|♪ คีย์บอร์ดอุ่นๆ นำเรื่อง ♪
                10|ในวันที่ฟ้ามืดมนมองไม่เห็นเส้นทาง
                20|ยังมีแสงดาวเหนือคอยส่องนำใจเสมอ
                32|♪ ท่อนฮุก ♪
                38|ไม่ว่าจะไกลเพียงใดขอแค่ไม่หยุดเดิน
                50|เสียงเพลงนี้จะอยู่เคียงข้างเธอทุกคืน
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-112",
            title = "Golden Groove Live",
            artist = "Studio Collective (Demo)",
            category = "สากล",
            durationSec = 204,
            bpm = 122,
            musicalKey = "C",
            coverVariant = 1,
            isDemo = true,
            playCount = 148,
            lyrics = """
                0|♪ Live Drum Count-in ♪
                8|Feel the music moving through the floor
                18|Turn the master up and let it glow
                28|Chorus drops and everyone is singing
                40|Keep the rhythm flowing through the night
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-113",
            title = "ร็อกไร้ขีดจำกัด",
            artist = "Voltage X (Demo)",
            category = "ร็อก",
            durationSec = 216,
            bpm = 146,
            musicalKey = "Em",
            coverVariant = 2,
            isDemo = true,
            playCount = 104,
            lyrics = """
                0|♪ กีตาร์ไฟฟ้าทรงพลัง ♪
                10|ทะยานข้ามกำแพงเสียงแห่งค่ำคืน
                20|ไม่มีสิ่งใดหยุดยั้งหัวใจคนรักเพลง
                32|ปลุกพลังในตัวคุณให้ก้องกังวาน
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-114",
            title = "ลมหนาวกับกาแฟอุ่น",
            artist = "Acoustic Morning (Demo)",
            category = "ป๊อป",
            durationSec = 192,
            bpm = 94,
            musicalKey = "F",
            coverVariant = 0,
            isDemo = true,
            playCount = 87,
            lyrics = """
                0|♪ เสียงคอร์ดอคูสติก ♪
                10|ลมหนาวพัดผ่านหน้าต่างในยามเช้า
                20|เสียงเพลงเบาๆ เติมความหมายให้วันใหม่
                32|รอยยิ้มเรียบง่ายที่แสนมีค่าในหัวใจ
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-115",
            title = "เสียงเพลงจากทุ่งนา",
            artist = "สายลมชนบท (Demo)",
            category = "เพื่อชีวิต",
            durationSec = 228,
            bpm = 86,
            musicalKey = "Am",
            coverVariant = 0,
            isDemo = true,
            playCount = 96,
            lyrics = """
                0|♪ ขลุ่ยไทยผสานกีตาร์ ♪
                12|หอมกลิ่นดินกลิ่นข้าวหลังฝนตกใหม่
                24|ความสุขแท้จริงซ่อนอยู่ใกล้แค่เอื้อม
                36|ร้องเพลงบ้านเกิดให้หัวใจอิ่มเอม
            """.trimIndent()
        ),
        SongEntity(
            code = "CJ-116",
            title = "Velvet Sax Lounge",
            artist = "Late Night Quartet (Demo)",
            category = "แจ๊ส",
            durationSec = 236,
            bpm = 78,
            musicalKey = "Bb",
            coverVariant = 2,
            isDemo = true,
            playCount = 73,
            lyrics = """
                0|♪ Smooth Lounge Intro ♪
                12|Golden reflections dance across the glass
                24|Every whisper turns into a melody
                36|Stay a little longer in this velvet dream
            """.trimIndent()
        )
    )
}
