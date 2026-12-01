# Club Finance Manager

Desktop budget and audit ledger built in Java Swing for managing student club events at BITS Pilani, Dubai Campus (`MAC F212 / CS F213` Mini-Project).

**Author:** Ruben Joel Pereira (`2025ADPS0593U`) — Team #71 ("SinglePlayer")

## Features
- Three event types (`FlagshipFest`, `ClubWorkshop`, `CharityFundraiser`) extending abstract `CampusEvent`
- Guarded expense logging with custom checked exceptions (`InvalidTransactionException`, `InsufficientFundsException`)
- Audit compliance check (`Auditable` interface, `AED 5,000` review threshold) and `.txt` report export
- Case-insensitive filtering and multi-criteria sorting (`Comparable` + `Comparator`)
- CSV persistence via Singleton `StorageManager` and 30-second daemon `AutoSaveTask`

## Compile & Run (JDK 11+)
```bash
javac -encoding UTF-8 -d bin src/clubfinance/*.java
java -cp bin clubfinance.ClubFinanceApp