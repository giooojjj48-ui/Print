package com.printdirect.app

data class PrinterModel(
    val id: String,
    val brand: String,
    val model: String,
    val type: String,
    val color: Boolean,
    val usb: Boolean,
    val wifi: Boolean,
    val protocol: String,
    var mode: String = if (usb) "usb" else "wifi",
    var ip: String = ""
) {
    val fullName: String get() = "$brand $model".trim()
}

object PrinterDatabase {
    val catalog: List<PrinterModel> = listOf(
        // Canon (Old & New, exact models including G2012)
        PrinterModel("cn-g1000", "Canon", "PIXMA G1000", "Ink Tank", true, true, false, "Canon BJ / USB"),
        PrinterModel("cn-g1010", "Canon", "PIXMA G1010", "Ink Tank", true, true, false, "Canon BJ / USB"),
        PrinterModel("cn-g1020", "Canon", "PIXMA G1020", "Ink Tank", true, true, false, "Canon BJ / USB"),
        PrinterModel("cn-g2000", "Canon", "PIXMA G2000", "Ink Tank", true, true, false, "Canon BJ / USB"),
        PrinterModel("cn-g2010", "Canon", "PIXMA G2010", "Ink Tank", true, true, false, "Canon BJ / USB"),
        PrinterModel("cn-g2012", "Canon", "PIXMA G2012", "Ink Tank", true, true, false, "Canon BJ / USB"),
        PrinterModel("cn-g2020", "Canon", "PIXMA G2020", "Ink Tank", true, true, false, "Canon BJ / USB"),
        PrinterModel("cn-g2060", "Canon", "PIXMA G2060", "Ink Tank", true, true, false, "Canon BJ / USB"),
        PrinterModel("cn-g2730", "Canon", "PIXMA G2730", "Ink Tank", true, true, false, "Canon BJ / USB"),
        PrinterModel("cn-g3000", "Canon", "PIXMA G3000", "Ink Tank", true, true, true, "IPP / Wi-Fi / USB"),
        PrinterModel("cn-g3010", "Canon", "PIXMA G3010", "Ink Tank", true, true, true, "IPP / Wi-Fi Direct"),
        PrinterModel("cn-g3012", "Canon", "PIXMA G3012", "Ink Tank", true, true, true, "IPP / Wi-Fi Direct"),
        PrinterModel("cn-g3020", "Canon", "PIXMA G3020", "Ink Tank", true, true, true, "IPP / Mopria / AirPrint"),
        PrinterModel("cn-g3770", "Canon", "PIXMA G3770", "Ink Tank", true, true, true, "IPP / Mopria / AirPrint"),
        PrinterModel("cn-e410", "Canon", "PIXMA E410", "Ink Tank", true, true, false, "Canon BJ / USB"),
        PrinterModel("cn-e470", "Canon", "PIXMA E470", "Ink Tank", true, true, true, "IPP / Wi-Fi Direct"),
        PrinterModel("cn-e477", "Canon", "PIXMA E477", "Ink Tank", true, true, true, "IPP / Wi-Fi Direct"),
        PrinterModel("cn-lbp2900", "Canon", "imageCLASS LBP2900", "Laser", false, true, false, "CAPT / USB"),
        PrinterModel("cn-lbp2900b", "Canon", "imageCLASS LBP2900B", "Laser", false, true, false, "CAPT / USB"),
        PrinterModel("cn-lbp6030w", "Canon", "imageCLASS LBP6030w", "Laser", false, true, true, "UFR II LT / Wi-Fi"),
        PrinterModel("cn-mf3010", "Canon", "imageCLASS MF3010", "Laser", false, true, false, "UFR II LT / USB"),
        PrinterModel("cn-mf244dw", "Canon", "imageCLASS MF244dw", "Laser", false, true, true, "IPP / Mopria / AirPrint"),
        // Epson (Old & New)
        PrinterModel("ep-l130", "Epson", "EcoTank L130", "Ink Tank", true, true, false, "ESC/P-R / USB"),
        PrinterModel("ep-l210", "Epson", "EcoTank L210", "Ink Tank", true, true, false, "ESC/P-R / USB"),
        PrinterModel("ep-l220", "Epson", "EcoTank L220", "Ink Tank", true, true, false, "ESC/P-R / USB"),
        PrinterModel("ep-l360", "Epson", "EcoTank L360", "Ink Tank", true, true, false, "ESC/P-R / USB"),
        PrinterModel("ep-l380", "Epson", "EcoTank L380", "Ink Tank", true, true, false, "ESC/P-R / USB"),
        PrinterModel("ep-l3110", "Epson", "EcoTank L3110", "Ink Tank", true, true, false, "ESC/P-R / USB"),
        PrinterModel("ep-l3115", "Epson", "EcoTank L3115", "Ink Tank", true, true, false, "ESC/P-R / USB"),
        PrinterModel("ep-l3150", "Epson", "EcoTank L3150", "Ink Tank", true, true, true, "ESC/P-R / Wi-Fi Direct"),
        PrinterModel("ep-l3210", "Epson", "EcoTank L3210", "Ink Tank", true, true, false, "ESC/P-R / USB"),
        PrinterModel("ep-l3215", "Epson", "EcoTank L3215", "Ink Tank", true, true, false, "ESC/P-R / USB"),
        PrinterModel("ep-l3250", "Epson", "EcoTank L3250", "Ink Tank", true, true, true, "ESC/P-R / Wi-Fi Direct"),
        PrinterModel("ep-l3251", "Epson", "EcoTank L3251", "Ink Tank", true, true, true, "ESC/P-R / Wi-Fi Direct"),
        PrinterModel("ep-l4260", "Epson", "EcoTank L4260", "Ink Tank", true, true, true, "IPP / Mopria / AirPrint"),
        PrinterModel("ep-l805", "Epson", "EcoTank L805", "Ink Tank", true, true, true, "ESC/P-R / Wi-Fi"),
        PrinterModel("ep-l8050", "Epson", "EcoTank L8050", "Ink Tank", true, true, true, "ESC/P-R / Wi-Fi Direct"),
        PrinterModel("ep-tmt82", "Epson", "TM-T82III", "Thermal", false, true, false, "ESC/POS / USB"),
        // HP (Old & New)
        PrinterModel("hp-1005", "HP", "LaserJet 1005", "Laser", false, true, false, "Host / USB"),
        PrinterModel("hp-1020", "HP", "LaserJet 1020", "Laser", false, true, false, "Host / USB"),
        PrinterModel("hp-1020p", "HP", "LaserJet 1020 Plus", "Laser", false, true, false, "Host / USB"),
        PrinterModel("hp-p1007", "HP", "LaserJet P1007", "Laser", false, true, false, "Host / USB"),
        PrinterModel("hp-p1108", "HP", "LaserJet P1108", "Laser", false, true, false, "Host / USB"),
        PrinterModel("hp-m1005", "HP", "LaserJet M1005 MFP", "Laser", false, true, false, "Host / USB"),
        PrinterModel("hp-m1136", "HP", "LaserJet Pro M1136 MFP", "Laser", false, true, false, "PCL / USB"),
        PrinterModel("hp-m126a", "HP", "LaserJet Pro M126a", "Laser", false, true, false, "PCLm / USB"),
        PrinterModel("hp-m126nw", "HP", "LaserJet Pro M126nw", "Laser", false, true, true, "IPP / PCLm / Wi-Fi"),
        PrinterModel("hp-it315", "HP", "Ink Tank 315", "Ink Tank", true, true, false, "PCL3 GUI / USB"),
        PrinterModel("hp-it319", "HP", "Ink Tank 319", "Ink Tank", true, true, false, "PCL3 GUI / USB"),
        PrinterModel("hp-it415", "HP", "Ink Tank Wireless 415", "Ink Tank", true, true, true, "IPP / Wi-Fi Direct"),
        PrinterModel("hp-it419", "HP", "Ink Tank Wireless 419", "Ink Tank", true, true, true, "IPP / Wi-Fi Direct"),
        PrinterModel("hp-st520", "HP", "Smart Tank 520", "Ink Tank", true, true, false, "PCL3 GUI / USB"),
        PrinterModel("hp-st580", "HP", "Smart Tank 580", "Ink Tank", true, true, true, "IPP / Mopria / AirPrint"),
        PrinterModel("hp-st750", "HP", "Smart Tank 750", "Ink Tank", true, true, true, "IPP / Mopria / AirPrint"),
        PrinterModel("hp-dj2331", "HP", "DeskJet 2331", "Ink Tank", true, true, false, "PCL3 GUI / USB"),
        PrinterModel("hp-dj2723", "HP", "DeskJet 2723", "Ink Tank", true, true, true, "IPP / Mopria / AirPrint"),
        // Brother
        PrinterModel("br-t220", "Brother", "DCP-T220", "Ink Tank", true, true, false, "GDI / USB"),
        PrinterModel("br-t420w", "Brother", "DCP-T420W", "Ink Tank", true, true, true, "IPP / Wi-Fi Direct"),
        PrinterModel("br-t520w", "Brother", "DCP-T520W", "Ink Tank", true, true, true, "IPP / Mopria / AirPrint"),
        PrinterModel("br-t820dw", "Brother", "DCP-T820DW", "Ink Tank", true, true, true, "IPP / Mopria / AirPrint"),
        PrinterModel("br-l2321d", "Brother", "HL-L2321D", "Laser", false, true, false, "PCL / USB"),
        PrinterModel("br-l2541dw", "Brother", "DCP-L2541DW", "Laser", false, true, true, "IPP / PCL6 / AirPrint"),
        // Samsung / Pantum / Xerox / Ricoh / Kyocera / TVS / Zebra
        PrinterModel("sm-m2020w", "Samsung", "Xpress M2020W", "Laser", false, true, true, "SPL / Wi-Fi"),
        PrinterModel("pt-p2500w", "Pantum", "P2500W", "Laser", false, true, true, "GDI / IPP / Wi-Fi"),
        PrinterModel("pt-m6500w", "Pantum", "M6500W", "Laser", false, true, true, "IPP / Mopria"),
        PrinterModel("xr-3020", "Xerox", "Phaser 3020BI", "Laser", false, true, true, "IPP / AirPrint"),
        PrinterModel("rc-111", "Ricoh", "SP 111", "Laser", false, true, false, "DDST / USB"),
        PrinterModel("ky-m2040dn", "Kyocera", "ECOSYS M2040dn", "Laser", false, true, false, "PCL6 / IPP"),
        PrinterModel("tvs-3200", "TVS", "RP 3200 Star", "Thermal", false, true, false, "ESC/POS / USB"),
        PrinterModel("zb-zd220", "Zebra", "ZD220", "Thermal", false, true, false, "ZPL / EPL / USB"),
        PrinterModel("gen-ipp", "Generic", "Universal IPP / Wi-Fi Printer", "Laser", true, false, true, "IPP / Mopria / AirPrint"),
        PrinterModel("gen-usb", "Generic", "Universal USB Printer", "Laser", true, true, false, "USB / PCL / GDI")
    )

    fun matchUsbDevice(manufacturer: String?, productName: String?): PrinterModel? {
        val hay = "${manufacturer ?: ""} ${productName ?: ""}".lowercase()
        if (hay.isBlank()) return null
        return catalog.firstOrNull { p ->
            val short = p.model.lowercase()
                .replace("pixma ", "")
                .replace("ecotank ", "")
                .replace("imageclass ", "")
                .replace("laserjet ", "")
                .replace("smart tank ", "")
            hay.contains(short)
        }
    }
}
