# Nhật ký chỉnh sửa NRO Offline (APK → JAR KKrot v2.0.6)

Tài liệu này ghi lại **toàn bộ** tính năng, bản vá bytecode, hook trampoline và mã nguồn mod đã áp dụng vào bản JAR `Ngoc_Rong_HD_By_KKrot_v2.0.6_mod.jar` (để dễ tra cứu và sửa lại sau này).

---

## 1. Tổng quan file & công cụ build

| Thành phần | Đường dẫn | Ghi chú |
|---|---|---|
| APK gốc | `c:\Users\as\Downloads\NRO-OFFLINE\Ngoc Rong Offline.apk` | Không ghi đè |
| APK đã mod | `c:\Users\as\Downloads\NRO-OFFLINE\Ngoc Rong Offline_mod.apk` | `176,448,890` bytes (tham chiếu gốc) |
| JAR gốc | `c:\Users\as\Downloads\NRO-OFFLINE\Ngoc_Rong_HD_By_KKrot_v2.0.6\Ngoc_Rong_HD_By_KKrot_v2.0.6.jar` | `154,601,678` bytes, `5,408` entries, không ghi đè |
| **JAR đã mod (mới nhất)** | `c:\Users\as\Downloads\NRO-OFFLINE\Ngoc_Rong_HD_By_KKrot_v2.0.6\Ngoc_Rong_HD_By_KKrot_v2.0.6_mod.jar` | `154,680,602` bytes, `5,420` entries (`+12` class mod) |
| Script build JAR | `C:\Users\as\.gemini\antigravity\brain\f27d98cf-bd3d-4155-932d-cba0e2646f81\scratch\kkrot_j2me\build_kkrot_full.py` | Chạy `python build_kkrot_full.py` để rebuild |
| Stub compile-time | `...\scratch\kkrot_j2me\gen_stubs.py` → `stubs\x\*.java` | Chỉ dùng lúc compile, **không** đóng gói vào JAR |
| Source mod thuần J2ME | `...\scratch\kkrot_j2me\src\mod\AdminMenu.java` | Menu, Admin, Ôsin, Ký gửi, Lý Tiểu Nương, chat `cheat`, tốc độ |
| Source mod Boss | `...\scratch\kkrot_j2me\src\mod\BossManager.java` | Danh sách Boss, lọc/gộp dạng, part, `Thách đấu`, auto-spawn |
| Source mod tên Bot | `...\scratch\kkrot_j2me\src\mod\BotNameGen.java` | Sinh tên bot đa dạng theo kiểu `src-25-06`, chữ thường |

### Ràng buộc tương thích J2ME (PC KEmulator & Android J2ME Loader)
- Toàn bộ `12` class mới (`mod/*.class`) và các class `x/*.class` đã vá giữ **`major version: 47, minor: 0`** (CLDC-1.1 / MIDP-2.0).
- **Không dùng** trong `mod/*`: `java.lang.reflect.*`, `java.lang.StringBuilder`, `java.util.HashMap`, `java.util.ArrayList`, `java.util.Locale`, `java.text.SimpleDateFormat`, `invokedynamic`, `StackMapTable`, `BootstrapMethods`.
- Kết quả verify gần nhất:
  - `testzip = None`, `5,408 → 5,420` mục.
  - Cross-verify: **100%** `CONSTANT_Class` (`x/*`), `Fieldref`, `Methodref` từ `mod/*` đều resolve hợp lệ và `public`.
  - `d8 --min-api 21`: `exit=0` (`30` classes, `classes.dex = 804,944` bytes).

---

## 2. Bảng đối chiếu toàn bộ tính năng APK → JAR

| # | Tính năng | APK mod | JAR mod | Ghi chú chi tiết |
|---|---|---|---|---|
| 1 | Menu `offline cheat` gom nhóm (`Admin \| Menu TNSM \| Nhiệm vụ \| Boss \| Linh tinh \| Cửa hàng miễn phí`) | Có | **Có** | `AdminMenu.onTick()` rebuild menu khi tag là `"offline cheat"` |
| 2 | Menu `Admin` (Ngọc rồng, Đệ tử, Lấy item, Boss, Mini-Boss, Đóng) + popup thống kê (RAM, Boss sống/tổng) | Có | **Có** | `openAdminMenu()` + `showAdminStatsPopup()` |
| 3 | Menu `Đệ tử` đủ 5 loại (Thường, Mabư, Uub, Kid Beer, Kid Jiren) + cảnh báo tháo đồ + chặn đổi khi còn đồ/hợp thể | Có | **Có** | `openPetSelectMenu()` + `givePetByType()` → `xg8h.x3u4(x7cd, B, B)` |
| 4 | Nút `Lấy item` (form 4 ô: Id Item, ID OPTION, PARAM, Số lượng) | Có | **Có** | `openGetItemForm()` + `handleGetItemSubmit()` (`xy1y`) |
| 5 | Menu `Boss` (thay nút xem lịch cũ bằng Danh sách Boss, giữ Spawn boss / One hit mob/boss) | Có | **Có** | `openBossCheatMenu()` |
| 6 | Menu `Linh tinh` (Dungeon key, Rồng thần, Bất tử, Vàng/Ngọc, Nhận đệ tử 5 loại có cảnh báo, Đầy bình, Học tuyệt kỹ, Thêm BOT, Hồi HP/KI) + `Lý Tiểu Nương`, giữ riêng `Cửa hàng miễn phí` | Có | **Có** | `openMiscCheatMenu()` |
| 7 | Danh sách Boss gốc (`x9jw`): đúng part (`head`, `body`, `leg`, `headIcon=-1`), trạng thái `ACTIVE` / `DIE` (`REST → DIE`, hiện `=))`), chặn TP boss DIE | Có | **Có** | `BossManager.openBossListPanel()` + `computeBossState()` |
| 8 | Nút `Thách đấu` gốc dịch chuyển thẳng tới Boss | Có | **Có** | Đổi listener của nút `id=9999` sang `BOSS_TP_LISTENER` |
| 9 | Lọc boss thừa, gộp dạng 2/3 (Fide, Cooler, Frost, Xên, Bojack/Siêu Bojack, Cumber, Black Goku, Fide vàng — ưu tiên dạng sống), đưa `Black Goku` và `Cumber` xuống cuối | Có | **Có** | `isExcludedWorldBoss()`, `canonicalBossKey()`, `bottomBossOrder()` |
| 10 | Auto-spawn world boss: đợt đầu ngẫu nhiên `1–5` phút, chết hồi sinh sau `10` phút + xoá bit kill ngày (`xxx5`) | Có | **Có** | `BossManager.syncBossRespawnTimers()` |
| 11 | Giảm giáp Boss: nâng sát thương tối đa mỗi đòn từ `1% → 10%` maxHP | Có | **Có** | Patch bytecode `x/xm4j.class @ 0x27c60` |
| 12 | NPC Ôsin (map 154 Hành tinh Bill): đổi tại chỗ `Về thánh địa` → `Cửa hàng` (giữ bong bóng thoại), mở shop gốc `shop_id=14` bán `880` (10 ngọc), `881` (10 ngọc), `882` (500K vàng) | Có | **Có** | `openOsinNativeShop()` + `buyOsinItem()` |
| 13 | Hiệu ứng ăn `880`/`881`/`882` (1 món/lần, icon đếm ngược 10p bằng clock `x92o.x3u4()`, cộng chỉ số thật vào `x7cd` & `xyhq`, không spam toast) | Có | **Có** | `useOsinMealItem()` + `syncOsinMealBuffNow()` + `applyOsinMealBonus()` |
| 14 | NPC Ký gửi (`xb73`): thêm item cấp 2 (`1150, 1151, 1152, 1153`) + `Bánh tét` (`752`, +20% HP/KI/SĐ 45p, icon `7079`) + `Bánh chưng` (`753`, +30% HP/KI/SĐ 45p, icon `7080`) | Có | **Có** | `syncKyGuiBuffItems()` + `useCakeItem()` + `applyCakeBonus()` + gỡ `ACC_FINAL` cho `xb73.x1oh` |
| 15 | Tăng số lượng bày bán của bot ký gửi `+50%` (`34–42 → 51–59` món) | Có | **Có** | Patch bytecode `x/xb73.class` (10 vị trí) |
| 16 | NPC Lý Tiểu Nương (ID `54`, map `5` Đảo Kamê) tự spawn tại `(1304, 408)` + 3 minigame (`Kéo Búa Bao`, `Con số may mắn`, `Chọn ai đây`) | Có | **Có** | `syncLyTieuNuongNpc()` + menu truy cập từ `Linh tinh` |
| 17 | Tăng bot nền `+20%` (cap `10 → 12` & nâng roll `+8`) | Có | **Có** | Patch `x/xle6.class @ 0x255cd` + trampoline `botRoll(I)I` |
| 18 | Tăng bot săn boss `+54%` (`70/20/10 → 15/45/40`) | Có | **Có** | Patch `x/xle6.class @ 0xe0e5` |
| 19 | Tên bot đa dạng kiểu `src-25-06`, **100% chữ thường** | Có | **Có** | `BotNameGen.java` + lowercase `204` literal trong `x/x13f.class` |
| 20 | Bỏ tab hành trang đệ tử (`HT Đệ tử`) | Có | **Có** | Patch `x/x9jw.class @ 0x78cf` & `0x7a2c` |
| 21 | Sửa icon ngọc lòi ra khỏi tab hành trang (`130→100`, chữ `140→110`) | Có | **Có** | Patch `x/x9jw.class @ 0x1021e` & `0x10261` |
| 22 | Chat `cheat` / `CHEAT` mở menu cheat (giữ cả mật khẩu gốc `NgocRongOfflineByKKrot_Debug_Menu`) | Có | **Có** | Trampoline `x/xc6c.class @ 34` → `isCheatChat(String)` |
| 23 | Tốc độ game mặc định `cheat2` (x2), chat `cheat1..cheat20` đổi tốc độ | Android `GameSpeed` | **Có** | Trampoline 10 vị trí `27L` trong `x/xgta.run()V` → `frameDelayMs()J` |
| 24 | Shop Danh hiệu của Santa (`shop_id = 26`, nút `Cửa hàng Danh hiệu`) | Không | **Đã xoá / trả về như cũ** | Đã gỡ `id == 350`, block chèn nút thứ 5 trong `onTick()` và nút `Danh hiệu` trong `openAdminMenu()` |

### Các khác biệt chỉ dành riêng cho Android (không cần port sang J2ME JAR)
- `classes5.dex`, `classes8.dex`, `classes12.dex`, `classes13.dex`: phần UI/shell Android (`TextBox`, `SettingsActivity`, `FpsCounter`, điều khiển cảm ứng).
- `classes21.dex`:
  - `x1at.<clinit>` (`analog` joystick Android) — J2ME dùng phím/layout gốc.
  - `x2y3.x3u4` (khôi phục mã save clipboard Android) — không áp dụng trên J2ME.
  - `xqdt.xvkd` (cờ `isPlaySound` Android) — J2ME dùng cài đặt âm thanh gốc.
  - `xlrn.x3u4` (hook mở menu cheat từ bản Android) — trên JAR mở qua chat `cheat`/`CHEAT`.

---

## 3. Chi tiết kỹ thuật các bản vá bytecode trong JAR (`build_kkrot_full.py`)

### A. Trampoline hooks (không làm lệch offset bytecode gốc)
| Class & Method | Offset | Gốc | Mới | Chức năng |
|---|---|---|---|---|
| `x/xjcx.xvkd()V` | `2438` | `invokestatic x/xpw6.x3u4()V` | `invokestatic mod/AdminMenu.tickTrampoline()V` | Gọi `xpw6.x3u4()` rồi chạy `AdminMenu.onTick()` mỗi tick |
| `x/xle6.x3u4(IIII)I` | `48` | `invokestatic x/xle6.xvkd(I)I` | `invokestatic mod/AdminMenu.botRoll(I)I` | Cộng `+8` cho roll số lượng bot nền (`+20%`) |
| `x/xc6c.x3u4([B)Z` | `34` | `invokestatic x/xc6c.x3u4(String)Z` | `invokestatic mod/AdminMenu.isCheatChat(Ljava/lang/String;)Z` | Nhận `cheat`/`CHEAT`/mật khẩu gốc, đồng thời xử lý `cheat1..cheat20` |
| `x/xgta.run()V` | `240, 247, 406, 440, 517, 536, 543, 554, 805, 812` | `ldc2_w #21` (`140015`, `27L`) | `invokestatic mod/AdminMenu.frameDelayMs()J` | Điều chỉnh tốc độ game động (`27L / gameSpeed`, mặc định `gameSpeed = 2`) |

### B. Vá byte trực tiếp (`expect_and_patch`, giữ nguyên độ dài)
| Class | Offset | Hex cũ → Hex mới | Ý nghĩa |
|---|---|---|---|
| `x/xm4j.class` | `0x27c60` | `140201` → `100a85` | Đổi `ldc2_w 100L` sang `bipush 10; i2l` (chỉ áp dụng ở công thức sát thương boss: `1% → 10%` maxHP/đòn) |
| `x/xle6.class` | `0xe0e5` | `0310461014100a` → `03100f102d1028` | Roll bot săn boss: `70/20/10` → `15/45/40` (`+54%`) |
| `x/xle6.class` | `0x255cd` | `100a` → `100c` | Giới hạn bot nền mỗi map: `10 → 12` (`+20%`) |
| `x/xb73.class` | `0x4ae0` | `1010` → `1018` | Min trang bị ký gửi: `16 → 24` |
| `x/xb73.class` | `0x4aeb` | `1006` → `1009` | Min đá ký gửi: `6 → 9` |
| `x/xb73.class` | `0x4af6` | `05` → `06` | Min ngọc ký gửi: `2 → 3` |
| `x/xb73.class` | `0x4b00` | `1022` → `1033` | Tổng cơ bản ký gửi: `34 → 51` |
| `x/xb73.class` | `0x4b2d` | `1010` → `1018` | Clamp thấp trang bị: `16 → 24` |
| `x/xb73.class` | `0x4b44` | `1006` → `1009` | Clamp thấp đá: `6 → 9` |
| `x/xb73.class` | `0x4b5b` | `05` → `06` | Clamp thấp ngọc: `2 → 3` |
| `x/xb73.class` | `0x4b71` | `1014` → `101e` | Clamp cao trang bị: `20 → 30` |
| `x/xb73.class` | `0x4b88` | `1008` → `100c` | Clamp cao đá: `8 → 12` |
| `x/xb73.class` | `0x4b9f` | `07` → `08` | Clamp cao ngọc: `4 → 5` (giữ `iconst_5` = 1 byte) |
| `x/x9jw.class` | `0x78cf` | `b2032d` → `a7003a` | Trong `xmrf()V`, nhảy qua đoạn thêm tab `HT Đệ tử` |
| `x/x9jw.class` | `0x7a2c` | `2ab4` → `03ac` | Trong `xyhq()Z`, trả về `false` (vô hiệu hóa tab `HT Đệ tử`) |
| `x/x9jw.class` | `0x1021e` | `110082` → `110064` | Tọa độ X icon ngọc: `130 → 100` |
| `x/x9jw.class` | `0x10261` | `11008c` → `11006e` | Tọa độ X số ngọc: `140 → 110` |
| `x/x13f.class` | CP strings | Lowercase | Chuyển toàn bộ `204` literal tên bot sang chữ thường |

### C. Mở quyền `public` (chỉ sửa bit access flag, không đổi bytecode)
- **Mở `public` cấp class** (sửa lỗi `IllegalAccessError: failed to access class x.xzs3 from class mod.BossManager`):
  - `x/xzs3` (`0x30 → 0x31`) — dữ liệu Boss/Mini-Boss/Admin stats.
  - `x/xv8p` (`0x30 → 0x31`) — nhóm auto-spawn world boss.
  - `x/xns7` (`0x30 → 0x31`) — dòng vật phẩm ký gửi.
- **Gỡ cờ `ACC_FINAL` (`& ~0x10`)**:
  - `x/xb73.x1oh:[I` — cho phép ghi mảng buff ID kèm `1150, 1151, 1152, 1153`.
- **Mở `public` các field/method được `mod/*` gọi trực tiếp**:
  - `x/xfi1` (1 field), `x/xvdb` (2 field), `x/xzs3` (41 field), `x/xv8p` (4 field), `x/xm4j` (4 field, 4 method), `x/xle6` (2 field, 1 method), `x/xkj0` (1 method), `x/xns7` (2 field), `x/xb73` (2 field, 1 method), `x/xg8h` (1 method), `x/x6gh` (1 method), `x/x6wb` (1 method), `x/xzri` (1 field, 2 method).

---

## 4. Ghi chú xử lý sự cố thường gặp
- **Nếu sửa thêm class trong `x/*` bị gọi từ `mod/*`:** luôn kiểm tra cả cờ `public` ở **cấp class** lẫn **field/method** (`verify_all_refs_in_jar()` trong `build_kkrot_full.py` đã tự động kiểm tra bước này).
- **Nếu gán lại mảng `static final`:** nhớ gỡ cờ `ACC_FINAL` (`& ~0x10`) trước.
- **Khi thêm/sửa nút trong menu `xvdb` đang mở:** luôn tạo `xfi1` mới, đặt `menu.x3u4__show = false;` rồi gọi `menu.x3u4(rebuilt);` để layout tính lại `boolean[]` và `menuTemY[]`.
- **Rebuild nhanh khi sửa code mod:** chạy lệnh:
  ```powershell
  python "C:\Users\as\.gemini\antigravity\brain\f27d98cf-bd3d-4155-932d-cba0e2646f81\scratch\kkrot_j2me\build_kkrot_full.py"
  ```
