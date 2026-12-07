# F.CSA313 Lab 12 — Загварт суурилсан тест ба хязгаартай загвар шалгалт

**Оюутан:** Г. Нармандах  
**Оюутны дугаар:** B232270057

## Орчны мэдээлэл

Java хувилбарын бодит гаралт:

```text
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Homebrew (build 17.0.20.1+0)
OpenJDK 64-Bit Server VM Homebrew (build 17.0.20.1+0, mixed mode, sharing)
```

Maven хувилбарын бодит гаралт:

```text
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: /opt/homebrew/Cellar/maven/3.9.16/libexec
Java version: 17.0.20.1, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk@17/17.0.20.1/libexec/openjdk.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "26.6.2", arch: "aarch64", family: "mac"
```

## Лабораторийн зорилго

Энэ лабораторийн зорилго нь GumballMachine-ийн төлөв, үйл явдлын загвараас шилжилтийн тест зохиож, хязгаартай төлөвийн загвар шалгалтаар инвариантуудыг шалгах юм.

## A. GumballMachine-ийн FSM

Доорх төлөвийн диаграммыг `GumballMachine.java` файлын спецификацаас гаргасан. Үйл явдлын шилжилт 13 байна: IDLE төлөвөөс 4, READY төлөвөөс 5, SOLD_OUT төлөвөөс 4. Эхлэх үеийн үлдэгдлээс шалтгаалсан хоёр эхлэлийн шилжилтийг мөн үзүүлэв.

```mermaid
stateDiagram-v2
    [*] --> IDLE: initialize [gumballs > 0] / hasCoin = false
    [*] --> SOLD_OUT: initialize [gumballs == 0] / hasCoin = false

    IDLE --> READY: insertCoin() [always] / accept coin, return true
    IDLE --> IDLE: ejectCoin() [always] / ignore event, return false
    IDLE --> IDLE: turnCrank() [always] / ignore event, return false
    IDLE --> IDLE: refill(n) [n > 0] / add n gumballs, return true

    READY --> READY: insertCoin() [always] / return extra coin, return false
    READY --> IDLE: ejectCoin() [always] / eject coin, return true
    READY --> IDLE: turnCrank() [gumballs > 1] / dispense one, decrement gumballs, return true
    READY --> SOLD_OUT: turnCrank() [gumballs == 1] / dispense one, decrement gumballs, return true
    READY --> READY: refill(n) [n > 0] / add n gumballs, return true

    SOLD_OUT --> SOLD_OUT: insertCoin() [always] / return coin, return false
    SOLD_OUT --> SOLD_OUT: ejectCoin() [always] / ignore event, return false
    SOLD_OUT --> SOLD_OUT: turnCrank() [always] / ignore event, return false
    SOLD_OUT --> IDLE: refill(n) [n > 0] / add n gumballs, return true
```

`refill(n)` үйлдэлд `n <= 0` бол машины төлөв болон үлдэгдлийг өөрчлөхгүй, `false` буцаана. Энэ нь дээрх 13 үндсэн үйл явдлын шилжилтээс тусад нь авч үзэх хүчингүй оролтын зан төлөв юм.

## B. Шилжилтийн хамрах хүрээний тест

Хүснэгтэд 13 үндсэн шилжилт болон эхлэлийн хоёр тохиолдлыг тус тусад нь тестээр шалгав.

| № | Эх төлөв | Үйл явдал | Guard | Очих төлөв | JUnit тестийн метод |
|---:|---|---|---|---|---|
| 1 | IDLE | `insertCoin()` | `true` | READY | `idleInsertCoinAcceptsCoinAndMovesToReady` |
| 2 | IDLE | `ejectCoin()` | `true` | IDLE | `idleEjectCoinIsIgnored` |
| 3 | IDLE | `turnCrank()` | `true` | IDLE | `idleTurnCrankIsIgnored` |
| 4 | IDLE | `refill(n)` | `n > 0` | IDLE | `idleRefillAddsInventoryAndRemainsIdle` |
| 5 | READY | `insertCoin()` | `true` | READY | `readyInsertCoinReturnsExtraCoinAndRemainsReady` |
| 6 | READY | `ejectCoin()` | `true` | IDLE | `readyEjectCoinReturnsCoinAndMovesToIdle` |
| 7 | READY | `turnCrank()` | `gumballs > 1` | IDLE | `readyTurnCrankWithRemainingInventoryDispensesAndMovesToIdle` |
| 8 | READY | `turnCrank()` | `gumballs == 1` | SOLD_OUT | `readyTurnCrankForLastGumballDispensesAndMovesToSoldOut` |
| 9 | READY | `refill(n)` | `n > 0` | READY | `readyRefillAddsInventoryAndRemainsReady` |
| 10 | SOLD_OUT | `insertCoin()` | `true` | SOLD_OUT | `soldOutInsertCoinReturnsCoinAndRemainsSoldOut` |
| 11 | SOLD_OUT | `ejectCoin()` | `true` | SOLD_OUT | `soldOutEjectCoinIsIgnored` |
| 12 | SOLD_OUT | `turnCrank()` | `true` | SOLD_OUT | `soldOutTurnCrankIsIgnored` |
| 13 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `soldOutRefillAddsInventoryAndMovesToIdle` |
| I1 | Эхлэл | `initialize` | `initialGumballs > 0` | IDLE | `initialPositiveInventoryStartsInIdle` |
| I2 | Эхлэл | `initialize` | `initialGumballs == 0` | SOLD_OUT | `initialZeroInventoryStartsSoldOut` |

Хүчингүй нөхөлтийг тусад нь шалгав: `idleRefillWithZeroLeavesMachineUnchanged` нь IDLE төлөвт `refill(0)`, `readyRefillWithNegativeAmountLeavesMachineUnchanged` нь READY төлөвт `refill(-1)` ажиллуулж, `false` буцаах болон машин өөрчлөгдөхгүй байхыг батална.

`mvn clean test` командыг ажиллуулахад Maven 17 тест илрүүлсэн: 16 нь амжилттай, 1 нь унасан, алдаа 0, алгассан 0; үр дүн `BUILD FAILURE` байв. `readyTurnCrankForLastGumballDispensesAndMovesToSoldOut` тестийн `I3 requires hasCoin to be false outside READY` гэсэн шалгалт унаж, хамгийн сүүлийн бохийг олгосны дараа `hasCoin` нь `true` хэвээр байгааг илрүүлсэн.

Шилжилтийн хамрах хүрээ нь хүснэгтэд жагсаасан үйл явдал бүрийн сонгосон нөхцөлд зөвхөн нэг удаагийн үйлдлийг гүйцэтгэж байгааг батална. Энэ нь бүх боломжит үйл явдлын дараалал болон системийн бүх урт хугацааны зан төлөв зөв болохыг дангаараа батлахгүй.

## C. Хязгаартай загвар шалгагч

`ExplorerTest` нь `insertCoin()`, `ejectCoin()`, `turnCrank()` болон `refill(2)` гэсэн дөрвөн үйл явдлын дарааллыг эхний үлдэгдэл 0, 1, 3-аас эхлүүлэн 0-ээс 5 хүртэлх уртаар шалгав. Итератив гүнзгийрүүлэлтээр дарааллын уртыг өсгөж, урт бүрд гурван эхний үлдэгдлийн бүх дарааллыг үзсэн. Дараалал бүрт шинэ `GumballMachine` үүсгэн бүтэн дарааллыг гүйцэтгэсний дараа I1, I2, I3-ыг шалгаж, зөрчил илэрсэн ч нийт хайлтыг үргэлжлүүлэв.

`mvn test -Dtest=ExplorerTest` ажиллуулахад JUnit-ийн 1 тест унаж, алдаа 0, алгассан 0 байв (`BUILD FAILURE` нь зөрчлийн тоог 0 гэж хүлээсэн шалгалтаас үүдсэн). Шалгагч нийт 4095 дараалал шалгаж, 196 дараалалд инвариантын зөрчил илрүүлэв. Хамгийн богино эсрэг жишээ:

- Эхний үлдэгдэл: `1`
- Үйл явдлын дараалал: `insertCoin()`, `turnCrank()`
- Зөрчигдсөн инвариант: I3 (`hasCoin == (state == READY)`)

Энэ дараалалд сүүлийн бохь олгогдсоны дараа төлөв SOLD_OUT болж, харин `hasCoin` true хэвээр үлддэг. Итератив гүнзгийрүүлэлтийн ачаар эхлээд богино дарааллуудыг бүрэн шалгасан тул хадгалсан эсрэг жишээ нь загварын хүрээнд хамгийн богино зөрчил юм. Phase B уг зөрчлийг мөн илрүүлсэн: `readyTurnCrankForLastGumballDispensesAndMovesToSoldOut` тестийн `I3 requires hasCoin to be false outside READY` assertion яг энэ зөрчлийг заасан; шалгагч үүнтэй адил нөхцөлийг 4095 дарааллын хүрээнд шалгаж, 196 зөрчилтэй дарааллыг тоолсон.

## D. Эсрэг жишээний regression тест

Phase C-ийн хамгийн богино эсрэг жишээг `regressionLastGumballDispenseClearsCoinAndPreservesInvariant` тестэд яг тэр дарааллаар давтав: эхний үлдэгдэл 1, дараа нь `insertCoin()` болон `turnCrank()`. Тест SOLD_OUT төлөв, тэг үлдэгдэл, олгосон нэг бохь болон I3-ын дагуу `hasCoin == false` байхыг шалгана.

`mvn test -Dtest=GumballMachineTest` командыг үйлдвэрлэлийн засвар хийхээс өмнө ажиллуулахад 18 тестийн 2 нь унаж, алдаа 0, алгассан 0 байв (`BUILD FAILURE`). Шинэ regression тест `I3 requires hasCoin to be false outside READY` шалгалтад унасан: хүлээгдсэн `false`, бодит утга `true` байлаа. Phase B-ийн ижил шилжилтийн тест мөн унасан; бодит үр дүнгийн бүтэн гаралт `results/mvn-test-regression-red.txt` файлд хадгалагдсан.

### D2. Үндсэн шалтгаан ба засвар

`turnCrank()`-д бохь үлдсэн үед `hasCoin`-ийг `false` болгож IDLE төлөвт шилжүүлдэг байсан. Харин сүүлийн бохийг олгох салаа зөвхөн төлөвийг SOLD_OUT болгож, `hasCoin`-ийг цэвэрлээгүй тул I3 зөрчигдсөн. Засварт SOLD_OUT руу шилжих тэр салаанд `hasCoin = false` гэсэн нэг мөр нэмэв.

Үйлдвэрлэлийн кодын бодит diff:

```diff
@@ -64,6 +64,7 @@ public boolean turnCrank() {
             hasCoin = false;
             state = State.IDLE;
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
```

Засварын дараа `mvn test -Dtest=ExplorerTest` амжилттай дуусаж, 4095 дараалал шалгахад 0 зөрчил илэрсэн. `mvn clean test`-ийн бодит гаралтаар нийт 19 тест, failure 0, error 0, skipped 0, `BUILD SUCCESS` болсон; үүнд өмнө унаж байсан regression тест амжилттай орсон. Ийнхүү regression шалгалт засварын өмнө `false`-ийн оронд `true` авч унаж, засварын дараа бүтэн тестийн багцад тэнцсэн. Дараах нотолгоог тус тусад нь хадгалсан: `results/checker-clean.txt`, `results/mvn-test-final.txt`; өмнөх улаан үр дүнг `results/checker-bug.txt`, `results/mvn-test-regression-red.txt` файлд хэвээр үлдээв.

0–5 урттай дарааллыг шалгасан энэ үр дүн нь зөвхөн туршсан загвар, эхний үлдэгдэл болон үйл явдлын хүрээнд нотолгоо болно. Урт дараалал, өөр эхний үлдэгдэл эсвэл шалгагчид оруулаагүй үйл явдлыг хамраагүй тул бүх боломжит гүйцэтгэл зөв гэж батлахгүй. TLA+ зэрэг формаль загварчлалын хэрэгсэлд төлөв, шилжилт, invariant болон хугацааны шинжийг тодорхойлж, загварын хүрээнд илүү өргөн төлөвийн орон зайг шалгаж болно.

## Дүгнэлт

Загварт суурилсан тест нь системийн төлөв, үйл явдлын шилжилтийг ил тод болгож, тэдгээрээс системтэй тест гаргах боломж олгодог. Шилжилтийн хамрах хүрээ нь төлөв бүрийн жагсаасан шилжилт ажилласныг баталдаг ч бүх үйл явдлын дарааллыг хамрахгүй. Инвариант шалгалт нь гүйцэтгэлийн дараа төлөв ба өгөгдлийн хоорондын нөхцөлийг хянадаг. Хамгийн богино эсрэг жишээ сүүлийн бохь олгогдсоны дараа зоосны төлөв цэвэрлэгдээгүйг илчилсэн. Хязгаартай шалгалт зөвхөн сонгосон эхлэл болон гүний хүрээнд ажилладаг тул бүх боломжит гүйцэтгэлийн зөв байдлын баталгаа биш. TLA+ зэрэг хэрэгсэл формаль төлөв-шилжилтийн загвар болон хугацааны шинжийг тодорхойлон, загварын тохируулсан хүрээнд илүү өргөн шалгалт хийхэд тусалдаг. Нэг мөрийн засварын дараа checker 4095 дарааллыг зөрчилгүй шалгаж, бүх 19 JUnit тест амжилттай болсон.
