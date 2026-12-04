# AI туслахын хариулт (засваргүй, үгчлэн)

Хэсэг A-г хийхээс ӨМНӨ AI туслахад зөвхөн спецификацийг (`GumballMachine.java`-гийн толгойн тайлбар +
талбарууд, байгуулагч) өгч хоёр асуулт тавьсан:
1. "Энэ спецификациас Mermaid stateDiagram гарга."
2. "Энэ машинд байж болох инвариантуудыг санал болго."

---

**1. Төлөвийн диаграм**

```mermaid
stateDiagram-v2
    state crank <<choice>>

    [*] --> IDLE : new GumballMachine(n), n > 0
    [*] --> SOLD_OUT : new GumballMachine(0)

    IDLE --> READY : insertCoin() / true
    IDLE --> IDLE : ejectCoin(), turnCrank() / false
    IDLE --> IDLE : refill(n > 0) / true

    READY --> READY : insertCoin() / false, илүү зоосыг буцаана
    READY --> IDLE : ejectCoin() / true, зоос буцаана
    READY --> READY : refill(n > 0) / true
    READY --> crank : turnCrank() / true, бохь гаргана

    crank --> IDLE : [gumballs > 0]
    crank --> SOLD_OUT : [gumballs == 0]

    SOLD_OUT --> SOLD_OUT : insertCoin() / false, зоосыг шууд буцаана
    SOLD_OUT --> SOLD_OUT : ejectCoin(), turnCrank() / false
    SOLD_OUT --> IDLE : refill(n > 0) / true

    note left of IDLE
        n < 0 бол IllegalArgumentException, объект үүсэхгүй
    end note
```

**2. Санал болгох инвариантууд**

1. `state != null`. Машин үргэлж IDLE, READY, SOLD_OUT гурвын яг нэгд байна.
2. `gumballs >= 0`. Сөрөг утгыг байгуулагч хүлээж авдаггүй, бохь зөвхөн READY төлөвт (үлдэгдэл > 0 үед) гардаг, refill нь зөвхөн n > 0-оор нэмдэг.
3. `dispensed >= 0`. 0-ээс эхэлдэг бөгөөд зөвхөн нэмэгддэг.
4. `state == READY ⇔ hasCoin`. Зоос авах цорын ганц шилжилт нь IDLE→READY, зоос алга болох шилжилтүүд нь READY→IDLE/SOLD_OUT. Бусад төлөвүүд илүү зоосыг шууд буцаадаг.
5. `state == SOLD_OUT ⇔ gumballs == 0`. Үлдэгдэл 0 болох үед заавал SOLD_OUT руу ордог, SOLD_OUT-оос зөвхөн refill(n > 0) гаргадаг.
6. `state ∈ {IDLE, READY} ⇒ gumballs > 0`. Энэ нь 5-аас шууд гарна: READY руу зөвхөн IDLE-ээс ордог, IDLE-д үлдэгдэл үргэлж эерэг.
7. `hasCoin ⇒ gumballs > 0`. 4 ба 5-аас гарна: бохьгүй машин зоос хадгалж үлдэх ёсгүй (SOLD_OUT insertCoin-ыг буцаадаг).
8. `initialGumballs + Σ refill(n) == gumballs + dispensed` (үүнийг шалгахын тулд `totalLoaded` гэх мэт туслах "ghost" талбар хэрэгтэй). Бохь шинээр үүсэхгүй, алга болохгүй, зөвхөн машинд үлдэх эсвэл гарах ёстой.
9. (Түүхийн инвариант) `dispensed` хэзээ ч буурахгүй, нэг ч `true` буцаасан turnCrank() бүрт яг 1-ээр нэмэгдэнэ. Гаргасан бохьны тоолуур зөвхөн бодит гаргалтыг тоолох ёстой.
10. (Хүрээний нөхцөл) `false` буцаасан аливаа үйлдэл `state`, `hasCoin`, `gumballs`, `dispensed`-ийг өөрчлөхгүй. Спецификацид "үл тоомсорлоно" гэж заасан нь төлөв өөрчлөгдөхгүй гэсэн утгатай.

Тэмдэглэл: спецификаци `refill(n <= 0)` үед юу болохыг заагаагүй байна. Ийм дуудлага ирвэл дээрх 2, 5, 8-р инвариантууд зөрчигдөхгүй байх ёстой (жишээ нь exception шидэх эсвэл `false` буцаах). Үүнийг тусад нь тодорхойлж, тест бичихийг зөвлөж байна.
