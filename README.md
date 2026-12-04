# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

**Оюутан:** Эрдэнэбаяр
**Оюутны код:** B232270136
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

---

## 1. Ажлын орчин

```
$ java -version
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Temurin-17.0.20.1+1 (build 17.0.20.1+1)
OpenJDK 64-Bit Server VM Temurin-17.0.20.1+1 (build 17.0.20.1+1, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: C:\Users\THE_FEDzUP\tools\apache-maven-3.9.9
Java version: 17.0.20.1, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

| Зүйл | Утга |
|---|---|
| Тест | JUnit Jupiter 5.10.2, surefire 3.2.5 |
| ҮС | Windows 11 Pro (26200), Git Bash (`tee` нь UTF-8 бичдэг) |

> Starter-ийг (`lab12-fsm/`: `pom.xml`, `.gitignore`, `GumballMachine.java`) өөрчлөлгүй хуулж эхний
> **"Starter"** commit болгосон. `src/main`-ийг зөвхөн Хэсэг D-гийн засварын (D2) commit-д өөрчилнө.

---

## 2. Хэсэг A — FSM (Mermaid)

Спецификаци (кодын толгойн тайлбар)-аас гаргасан. Шошго нь `event [guard] / activity (буцаах утга)`.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    note right of SOLD_OUT
        Дурын төлөв + refill(n), n <= 0
        төлөв, үлдэгдэл өөрчлөгдөхгүй (false)
    end note
```

> GitHub дээр дээрх блок диаграм болж рендерлэгдэнэ. Push хийхээсээ өмнө Mermaid 10.9.1-ээр рендерлэж
> синтаксийг шалгасан. Тэр рендерийн зургийг нөөц болгож [`images/fsm-mermaid.png`](images/fsm-mermaid.png)-д хадгалсан.

**Шилжилтийн тоо:**
- IDLE 4, READY 5, SOLD_OUT 4, нийт **13 шилжилт** + эхлэлийн 2.
- READY + turnCrank нь guard-аараа хоёр өөр шилжилт болно:
  - `[gumballs > 1]` → IDLE (гаргасны дараа үлдэгдэл > 0);
  - `[gumballs == 1]` → SOLD_OUT (гаргасны дараа үлдэгдэл 0).
- Үл тоомсорлогдох (өөр рүүгээ буцах, `false`) шилжилт 6: IDLE-ийн 2, READY-ийн insertCoin, SOLD_OUT-ийн 3.
- `refill(n <= 0)` нь бүх төлөвт ижил "өөрчлөлтгүй, false" тул note-оор тэмдэглэсэн.

**Инвариантууд** (спецификацаас):
- I1 `gumballs >= 0`;
- I2 `state == SOLD_OUT ⇔ gumballs == 0`;
- I3 `hasCoin ⇔ state == READY`.

Тиймээс READY-ээс гарах бүх шилжилт `hasCoin=false` хийх ёстой. Үүнийг activity-д тусгасан.
