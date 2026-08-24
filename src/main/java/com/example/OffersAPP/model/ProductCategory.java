package com.example.OffersAPP.model;

public enum ProductCategory {
    // IT & DIGITAL
    HARDWARE,           // Računala, serveri, mrežna oprema
    SOFTWARE_LICENSE,   // Licence (Office, Windows, SaaS)
    DIGITAL_SERVICE,    // Hosting, domene, Cloud usluge

    // USLUGE (SERVICE)
    SERVICE_HOURLY,     // Radni sat (konzultacije, popravak)
    MAINTENANCE,        // Paušalno održavanje
    EDUCATION,          // Edukacije, tečajevi, treninzi

    // NOVO: DODANO ZA GRAĐEVINSKE / INŽENJERSKE USLUGE
    PROJECT_DOCUMENTATION, // Izrada troškovnika, projekata, nacrta, legalizacije (fiksna cijena/po komadu)
    ENGINEERING_SUPERVISION, // Stručni/projektantski nadzor, konzalting, vođenje projekata
    CONSTRUCTION_WORKS,   // Izvođenje građevinskih, obrtničkih ili instalaterskih radova

    // TRGOVINA & MATERIJAL
    CONSUMABLES,        // Potrošni materijal (toneri, papir, vijci)
    RAW_MATERIAL,       // Sirovina (ako se baviš proizvodnjom)
    FINISHED_GOODS,     // Gotovi proizvodi za daljnju prodaju

    // OSTALO
    TRANSPORT_LOGISTICS, // Troškovi dostave i prijevoza
    OTHER               // Sve što ne ulazi u gornje skupine
}