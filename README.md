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

---

## 3. Хэсэг B — Шилжилтийн 100% хамралттай тестүүд

`src/test/java/mn/edu/must/sqat/GumballMachineTest.java`-д шилжилт бүрд **нэг тест** бичсэн.
Тест бүр гурван хэсэгтэй: эх төлөвт хүргэх богино бэлтгэл (READY бол `new(n)` + `insertCoin()`),
event-ийн дуудалт, assert. Assert нь очих төлөв, буцаах утга, `gumballs`, `dispensed`-ийг шалгана.

| № | Эх төлөв | Event | Guard | Очих төлөв | Буцаах | Тестийн нэр |
|---|---|---|---|---|---|---|
| 0a | [*] | `new GumballMachine(n)` | n > 0 | IDLE | — | `t00a_newPositive_startsIdle` |
| 0b | [*] | `new GumballMachine(n)` | n == 0 | SOLD_OUT | — | `t00b_newZero_startsSoldOut` |
| 1 | IDLE | insertCoin | — | READY | true | `t01_idle_insertCoin_goesToReady` |
| 2 | IDLE | ejectCoin | — | IDLE (үл тоомсорлоно) | false | `t02_idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | — | IDLE (үл тоомсорлоно) | false | `t03_idle_turnCrank_ignored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | true | `t04_idle_refill_staysIdle` |
| 5 | READY | insertCoin | — | READY (илүү зоос буцаана) | false | `t05_ready_insertCoin_ignored` |
| 6 | READY | ejectCoin | — | IDLE | true | `t06_ready_ejectCoin_goesToIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | true | `t07_ready_turnCrank_moreThanOneLeft_goesToIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | true | `t08_ready_turnCrank_lastOne_goesToSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | true | `t09_ready_refill_staysReady` |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT (зоос шууд буцаана) | false | `t10_soldOut_insertCoin_rejected` |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT (үл тоомсорлоно) | false | `t11_soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT (үл тоомсорлоно) | false | `t12_soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | true | `t13_soldOut_refill_goesToIdle` |
| — | дурын | refill(n) | n ≤ 0 | өөрчлөлтгүй | false | `t14_anyState_refillNonPositive_noChange` |

Нэмэлтээр `t00c_newNegative_throws` нь байгуулагчийн `new GumballMachine(-1)` → IllegalArgumentException
гэдгийг шалгана. Энэ нь шилжилт биш.

```
mvn clean test 2>&1 | tee results/mvn-test-B.txt
```

`results/mvn-test-B.txt`: **Tests run: 17, Failures: 0, Errors: 0 — BUILD SUCCESS** (бүгд ногоон).
Тестүүд: 13 шилжилт + эхлэлийн 2 + refill(n ≤ 0) + сөрөг байгуулагч.

**Энэ юуг баталж байна вэ?**
- Загварын **13 шилжилт тус бүр + эхлэлийн 2-ыг яг нэг удаа**, тус тусад нь гүйцэтгэсэн
  (шилжилтийн 100% хамралт).
- Тест бүр очих төлөв, буцаах утга, үлдэгдлийн өөрчлөлт загвартай таарч байгааг харуулсан.

**Юуг баталж чадахгүй вэ?**
- Тест бүр **нэг** шилжилтийг цэвэр эхлэл (шинэ машин)-ээс шалгадаг. Тиймээс шилжилтийн **дараалал**
  (жишээ нь "зоос → бариул → ..."-ийн дараах байдал) шалгагддаггүй.
- Assert нь зөвхөн дээрх 4 ажиглалтыг харна. Төлөвийн нэрэнд харагддаггүй **далд талбар**
  (`hasCoin`)-ын төлөв загвартай нийцэж байгаа эсэхийг, мөн I1–I3 инвариант **бүх** төлөвт үнэн
  байгаа эсэхийг баталгаажуулахгүй.
- Ногоон тест нь "шалгасан зүйл маань зөв" гэсэн үг, "алдаа байхгүй" гэсэн үг биш.

---

## 4. Хэсэг C — Мини bounded model checker

`src/test/java/mn/edu/must/sqat/ExplorerTest.java` нь JUnit тест (`mvn test`-ээр ажилладаг):
- **Events:** `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`.
- **Эхний бохь:** 0, 1, 3.
- **Гүн:** 0, 1, …, 5 гэж **өсгөж** хайна (iterative deepening). Тухайн гүний бүх 4^гүн дарааллыг
  base-4 тоолуураар үүсгэнэ.
- Дараалал бүрийн эцэст I1, I2, I3-ыг шалгаж зөрчлийг **тоолно**. Хайлтыг зогсоохгүй.
- Хамгийн эхэнд олдсон зөрчлийг хадгална. Гүн өсөх тул тэр нь **хамгийн богино** сөрөг жишээ болно.
- Төгсгөлд `assertEquals(4095, total)` (бүх дараалал шалгагдсан) ба `assertEquals(0, violating)`.

```
mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt
```

`results/checker-bug.txt`:

```
depth 0:    3 sequences checked,    0 violating
depth 1:   12 sequences checked,    0 violating
depth 2:   48 sequences checked,    1 violating
depth 3:  192 sequences checked,    7 violating
depth 4:  768 sequences checked,   35 violating
depth 5: 3072 sequences checked,  153 violating
TOTAL sequences checked (depth 0..5, initial gumballs 0/1/3): 4095  (non-empty: 4092)
TOTAL violating sequences: 196
SHORTEST counterexample (depth 2): new GumballMachine(1) -> insertCoin -> turnCrank  ==> state=SOLD_OUT hasCoin=true gumballs=0  VIOLATES [I3 hasCoin <=> READY]
...
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

- **Нийт 4095 дараалал шалгасан.** (4⁰ + 4¹ + … + 4⁵) × 3 = 1365 × 3. Хоосон дарааллыг тоолохгүй бол 4092.
- **Зөрчилтэй нь 196.**
- **Хамгийн богино сөрөг жишээ (2 алхам):** `new GumballMachine(1)` → `insertCoin` → `turnCrank`.
  Үр дүн нь `state = SOLD_OUT`, `hasCoin = true`, `gumballs = 0`. Энэ нь
  **I3 `hasCoin ⇔ state == READY`**-ийг зөрчинө: машин бохь дууссан ч зоос "дотроо" байгаа гэж үзэж байна.

**Хэсэг B яагаад алдсан бэ?** Хэсэг B-ийн `t08_ready_turnCrank_lastOne_goesToSoldOut` тест **яг энэ
дарааллыг** (`new(1)` → `insertCoin` → `turnCrank`) гүйцэтгэсэн, шилжилт ч хамрагдсан. Гэвч тестийн
assert нь зөвхөн очих төлөв (`SOLD_OUT` ✓), буцаах утга (`true` ✓), `gumballs` (0 ✓), `dispensed` (1 ✓)-ийг
шалгасан. **`hasCoin`-ыг шалгаагүй.** FSM-ийн загварт `hasCoin` нь төлөвийн нэрэнд биш, далд талбарт
байгаа тул шилжилтийн хамралт түүнийг шалгахыг шаарддаггүй. Шилжилт **гүйцэтгэгдсэн** ч төлөвийн **бүх**
талбар зөв эсэх шалгагдаагүй. Checker харин I3-ыг дараалал бүрийн эцэст **автоматаар** шалгадаг тул
2 алхамтай дараалал дээр шууд барьсан.

Зөрчилтэй дарааллын тоо гүн бүрд хурдан өсдөг (1 → 7 → 35 → 153). Учир нь энэ байдал үүссэний дараа
`refill(2)` нь машиныг IDLE болгосон ч `hasCoin = true` хэвээр үлдэнэ. Нэг алдааны
**дагавар үр дагавар** олон дараалалд тархсан.
