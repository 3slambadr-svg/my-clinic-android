# عقد الشاشات المثيمة — لكل وكيل شاشة

## القاعدة الحاكمة

- `Skins.DEFAULT_ID` (`"default"`) → **الكود الحالي بالحرف**. ولا سطر يتغيّر.
- أي ثيم تاني → الشاشة ترسم بمكوّنات النموذج.

## الملفات: ملف جديد لكل شاشة، ومفيش تعديل في ملفات حد تاني

كل وكيل بيعمل **ملف جديد** واحد بس:

```
app/src/main/java/com/drbadr/myclinic/ui/themed/HomeScreen.kt        → ThemedHomeScreen
app/src/main/java/com/drbadr/myclinic/ui/themed/AppointmentsScreen.kt → ThemedAppointmentsScreen
app/src/main/java/com/drbadr/myclinic/ui/themed/PatientsScreen.kt     → ThemedPatientsScreen
app/src/main/java/com/drbadr/myclinic/ui/themed/PatientFileScreen.kt  → ThemedPatientFileScreen
app/src/main/java/com/drbadr/myclinic/ui/themed/InvoicesScreen.kt     → ThemedInvoicesScreen
app/src/main/java/com/drbadr/myclinic/ui/themed/AccountsScreen.kt     → ThemedAccountsScreen
app/src/main/java/com/drbadr/myclinic/ui/themed/ReportsScreen.kt      → ThemedReportsScreen
app/src/main/java/com/drbadr/myclinic/ui/themed/SuppliesScreen.kt     → ThemedSuppliesScreen
app/src/main/java/com/drbadr/myclinic/ui/themed/PrescriptionScreen.kt → ThemedPrescriptionScreen
app/src/main/java/com/drbadr/myclinic/ui/themed/SettingsScreen.kt     → ThemedSettingsScreen
app/src/main/java/com/drbadr/myclinic/ui/themed/ThemePickerScreen.kt  → ThemedThemePickerScreen
app/src/main/java/com/drbadr/myclinic/ui/themed/AssistantSettingsScreen.kt → ThemedAssistantSettingsScreen
```

**مفيش وكيل بيلمس `Screens.kt` ولا `Shell.kt` ولا `Skin.kt` ولا أي ملف مش بتاعه.** التوصيل
(`if (skin.id != DEFAULT_ID) ThemedXScreen(...) else <الحالي>`) بيتعمل في ملف واحد مركزي
(`ui/themed/Wiring.kt`) — **أنا اللي بكتبه**، مش الوكلاء.

## التوقيع الموحّد

```kotlin
@Composable
fun Themed<Name>Screen(
    state: AppState,          // نفس الـstate اللي الشاشة الحالية بتاخده
    skin: Skin = LocalSkin.current,
    // نفس الـcallbacks اللي الشاشة الحالية بتاخدها، بنفس الأسماء
)
```

- **البيانات والدوال من `state` زي ما هي.** مفيش بيانات وهمية، مفيش منطق جديد.
- **مفيش حذف وظيفة:** كل زرار وكل إجراء في الشاشة الحالية لازم يكون موجود.
- **مفيش شرح نصي جنب أي أيقونة** (قاعدة الدكتور).
- **الخطوط بـdp مش sp**، والمقاسات `1 CSS px = 1 dp` على 390dp.
- **الألوان كلها من `Skin`** — ممنوع أي `Color(0x…)` في ملف الشاشة (بوابة `S21` هتفشل).

## الحقول المتاحة في `Skin` (بعد التوسيع)

`light`/`dark` (Palette كامل) · `shapes` · `motion` · `glass` · `cardStyle` · `bar` ·
`hero`/`heroDark` · `icons` · `fontKey` · `fontDisplayKey` · `bgGlow` · `heroButton` ·
`cardShadow` · `barBg`/`barBgDark` · `easing`.

## قواعد القبول

1. الملف بيتبني لوحده (`gradle :app:compileClinicKotlin` أو الـCI).
2. الشاشة بتظهر ببيانات حقيقية في الديمو.
3. صورة للشاشة في الثيم اللي اشتغلت عليه + تأكيد إن «أساسي» ماتغيّرش.
4. مفيش `Color(0x…)` ولا نص إنجليزي في الواجهة.
