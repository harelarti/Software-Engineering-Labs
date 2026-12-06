<div dir="rtl">

# מעבדה 6 – OCSF: אפליקציית SimpleChat

**מגישים:** הראל טימור 329096721, גיא בלומנפלד 331823377

**קישור ל־repo (ענף lab6):**
<https://github.com/harelarti/Software-Engineering-Labs/tree/lab6>

## הסבר על המחלקות

| מחלקה | תפקיד |
|---|---|
| `AbstractClient` | ה־framework בצד הלקוח (לא שונתה). פותח `Socket` לשרת, מחזיק `ObjectOutputStream` ו־`ObjectInputStream`, ומריץ חוט שקורא הודעות ומעביר כל אחת ל־`handleMessageFromServer` (slot). |
| `AbstractServer` | ה־framework בצד השרת (לא שונתה). חוט שמקשיב ל־`ServerSocket`, ולכל חיבור חדש יוצר `ConnectionToClient`. מספק `listen`, `sendToAllClients` ו־hooks כמו `serverStarted` ו־`clientConnected`. |
| `ConnectionToClient` | חוט אחד לכל לקוח מחובר (לא שונתה). קורא ממנו הודעות ומעביר אותן ל־`handleMessageFromClient` של השרת; `sendToClient` שולח אליו. |
| `ChatIF` | ממשק עם מתודה אחת, `display`, כדי ש־`ChatClient` לא יהיה תלוי בסוג ממשק המשתמש. |
| `ChatClient` | יורש מ־`AbstractClient`. מממש את `handleMessageFromServer` (מציג את ההודעה דרך `ChatIF`) ואת `handleMessageFromClientUI`, ששולחת את השורה לשרת. כאן נוספה הפקודה `send`. |
| `ClientConsole` | ממשק המשתמש של הלקוח: מממש את `ChatIF`, קורא שורות מהמקלדת ומעביר אותן ל־`ChatClient`. ה־`main` מקבל host ו־port (ברירת מחדל `localhost` ו־3000). |
| `EchoServer` | יורש מ־`AbstractServer`. `handleMessageFromClient` מדפיס את ההודעה ושולח אותה בחזרה לכל הלקוחות (`sendToAllClients`). דורס גם את `serverStarted`, `serverStopped` ו־`clientConnected` כדי להדפיס הודעות. דורס גם את `listeningException`: ב־OCSF חוט ההאזנה מת בכל `IOException`, למשל כשבדיקת port (`Test-NetConnection`) מתחברת ומתנתקת בלי לשלוח כלום, ואז השרת מפסיק לקבל לקוחות בשקט. ה־hook מדפיס את השגיאה ומתחיל להאזין מחדש. ה־`main` מקבל port (ברירת מחדל 3000) וקורא ל־`listen`. |

שלוש מחלקות ה־OCSF נשארו כפי שהן, כמו שנדרש; כל ההתאמה לאפליקציה נעשית בתתי־מחלקות שדורסות slot ו־hooks.

## משימה 1א – שרת ולקוח על אותו מחשב

השרת והלקוח רצים מ־IntelliJ, כל אחד בלשונית משלו בחלון Run. בלקוח נשלחו הודעה רגילה והפקודה `send`, והשרת החזיר כל אחת לכל הלקוחות.

**צד הלקוח:**

![לקוח על אותו מחשב](screenshots/1-same-computer-client.png)

**צד השרת:** השרת מדפיס את החיבור ואת שתי ההודעות שקיבל.

![שרת על אותו מחשב](screenshots/1-same-computer-server.png)

## משימה 1ב – שרת ולקוח על שני מחשבים

השרת רץ על מחשב אחד, והלקוח על המחשב השני מקבל את כתובת ה־IPv4 של מחשב השרת במקום `localhost`:

```
java -jar SimpleChatServer.jar
java -jar SimpleChatClient.jar <IP of the server>
```

שני המחשבים מחוברים לאותה רשת (בבית; בקמפוס צריך hotspot של טלפון, כי רשת ה־Wi-Fi שם חוסמת את החיבור).

השרת רץ מ־IntelliJ על ה־Mac (`192.168.1.140`), והלקוח רץ מה־jar על מחשב Windows (`192.168.1.181`) באותה רשת. הלקוח שלח הודעה ואת הפקודה `send`.

**צד השרת (Mac):** השרת מדפיס את החיבור מ־`192.168.1.181` ואת שתי ההודעות.

![שרת על ה־Mac](screenshots/3-two-computers-server-mac.png)

**צד הלקוח (Windows):** בירוק השורות שנשלחו, ואחריהן מה שהשרת החזיר.

![לקוח על Windows](screenshots/3-two-computers-client-windows.png)

**צילום מהטלפון של שני המחשבים:** למעלה מחשב ה־Windows עם הלקוח, למטה ה־Mac עם השרת ב־IntelliJ.

![צילום מהטלפון](screenshots/3-two-computers-phone.jpg)

## משימה 2 – הפקודה send

ב־`ChatClient.handleMessageFromClientUI`: אם השורה שהוקלדה היא `send`, הלקוח שולח לשרת את הפרטים שלנו (שם משפחה, ת"ז וכתובת) במקום הטקסט עצמו. כל שורה אחרת נשלחת כרגיל.

```java
if (message.trim().equalsIgnoreCase("send"))
  sendToServer("Details: " + DETAILS);
else
  sendToServer(message);
```

בצילום: הקוד, ובחלון Run של הלקוח הפקודה `send` והפרטים שהשרת החזיר. ההודעה שהשרת קיבל מופיעה בצילום של צד השרת למעלה.

![הפקודה send](screenshots/2-send-command.png)

## קבצי JAR

שני קבצי jar נמצאים בתיקייה `jars/` של הענף: `SimpleChatServer.jar` ו־`SimpleChatClient.jar`. הם נבנים עם `mvn package` (שתי הרצות של `maven-jar-plugin`, כל אחת עם `Main-Class` משלה) ורצים כך:

```
java -jar SimpleChatServer.jar [port]
java -jar SimpleChatClient.jar [host] [port]
```

</div>
