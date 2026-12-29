package mod;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Random;
import java.util.Vector;
import x.x5j3;
import x.xav5;

public final class SmartBotAI implements x5j3 {
    private static final int STATE_IDLE = 0;
    private static final int STATE_APPROACHING = 1;
    private static final int STATE_TAUNTING = 2;
    private static final int STATE_INVITING = 3;

    private static final int CMD_ACCEPT_PK = 9101;
    private static final int CMD_NOOP = 9102;

    private static final SmartBotAI INSTANCE = new SmartBotAI();
    private static final Random RNG = new Random();

    private static final String[] TAUNT_CHATS = {
        "pk ko ku",
        "solo 1 ván ko bạn",
        "test dame tí ko",
        "làm ván giao hữu ko bro",
        "ra đây làm ván nào",
        "đứng đó làm gì, pk ko",
        "giao lưu vài chiêu ko",
        "solo nhẹ ván ko"
    };

    private static final String[] ACCEPT_REQ_CHATS = {
        "tui nè",
        "solo đi",
        "đây nè bạn",
        "làm ván luôn"
    };

    private static final String[] EXPIRE_CHATS = {
        "sợ à =))",
        "thôi để lần sau",
        "gà thế",
        "chán ghê"
    };

    private static final String[] WIN_CHATS = {
        "gà quá bro =))",
        "còn non lắm",
        "gg nhé",
        "tập thêm đi bạn"
    };

    private static final String[] LOSE_CHATS = {
        "mạnh thế",
        "cay thế",
        "ảo thật đấy",
        "chịu thua luôn"
    };

    private static boolean initAttempted = false;
    private static boolean resolved = false;

    private static Field fActiveDuel;
    private static Field fSpecialEvent;
    private static Method mGetBotChar;
    private static Method mGetBotProfile;
    private static Method mGetBotState;
    private static Method mSnapGround;
    private static Method mClampX;

    private static Method mIsLanBusy;
    private static Method mIsEventBusy;

    private static Method mGetScreen;
    private static Field fInvitePopup;
    private static Field fMapChars;

    private static Constructor<?> ctorPopup;
    private static Method mPopupShow;
    private static Field fPopupTimer;

    private static Method mMyChar;
    private static Method mChatBubble;
    private static Field fCharId;
    private static Field fCharName;
    private static Field fCharX;
    private static Field fCharY;
    private static Field fCharCxSend;
    private static Field fCharCySend;
    private static Field fCharDir;
    private static Field fCharStatus;
    private static Field fCharHp;
    private static Field fCharFlag;

    private static Field fBotActive;
    private static Field fBotRole;
    private static Field fBotState;
    private static Field fProfileName;

    private static int lastMapId = -1;
    private static long lastNow = 0L;
    private static long nextCheckAt = 0L;
    private static int activeBotId = -1;
    private static int state = STATE_IDLE;
    private static long stateSince = 0L;
    private static long tauntDelayMs = 2000L;
    private static boolean pendingChatTrigger = false;
    private static boolean chatTriggeredRun = false;
    private static Object lastInvitePopup = null;
    private static int idleTickCounter = 0;

    private SmartBotAI() {}

    private static void ensureInit() {
        if (initAttempted) return;
        initAttempted = true;
        try {
            ClassLoader cl = SmartBotAI.class.getClassLoader();
            Class<?> cXle6 = Class.forName("x.xle6", false, cl);
            Class<?> cX6qt = Class.forName("x.x6qt", false, cl);
            Class<?> cX7a4 = Class.forName("x.x7a4", false, cl);
            Class<?> cXyhq = Class.forName("x.xyhq", false, cl);
            Class<?> cX6we = Class.forName("x.x6we", false, cl);
            Class<?> cXjx9 = Class.forName("x.xjx9", false, cl);
            Class<?> cXfgk = Class.forName("x.xfgk", false, cl);
            Class<?> cX6uu = Class.forName("x.x6uu", false, cl);
            Class<?> cX1at = Class.forName("x.x1at", false, cl);
            Class<?> cX1uf = Class.forName("x.x1uf", false, cl);
            Class<?> cXfi1 = Class.forName("x.xfi1", false, cl);

            fActiveDuel = findField(cXle6, "x3u4", cX6qt, true);
            fSpecialEvent = findField(cXle6, "x3u4", cX7a4, true);
            mGetBotChar = findMethod(cXle6, "xvkd", new Class<?>[]{int.class}, cXyhq, true);
            mGetBotProfile = findMethod(cXle6, "x4qd", new Class<?>[]{int.class}, cX6we, true);
            mGetBotState = findMethod(cXle6, "x3u4", new Class<?>[]{int.class, boolean.class}, cXjx9, true);
            mSnapGround = findMethod(cXle6, "x004", new Class<?>[]{cXyhq, int.class, int.class}, int.class, true);
            mClampX = findMethod(cXle6, "x99k", new Class<?>[]{int.class}, int.class, true);

            mIsLanBusy = findMethod(cXfgk, "x3u4", new Class<?>[]{}, boolean.class, true);
            mIsEventBusy = findMethod(cX6uu, "xvkd", new Class<?>[]{}, boolean.class, true);

            mGetScreen = findMethod(cX1at, "x3u4", new Class<?>[]{}, cX1at, true);
            fInvitePopup = findField(cX1at, "x3u4", cX1uf, false);
            fMapChars = findField(cX1at, "x004", cXfi1, true);

            ctorPopup = cX1uf.getDeclaredConstructor();
            ctorPopup.setAccessible(true);
            mPopupShow = findMethod(cX1uf, "x3u4", new Class<?>[]{String.class, xav5.class, xav5.class}, void.class, false);
            fPopupTimer = findField(cX1uf, "x4qd", int.class, false);

            mMyChar = findMethod(cXyhq, "x3u4", new Class<?>[]{}, cXyhq, true);
            mChatBubble = findMethod(cXyhq, "x3u4", new Class<?>[]{String.class}, void.class, false);
            fCharId = findField(cXyhq, "x652", int.class, false);
            fCharName = findField(cXyhq, "x004", String.class, false);
            fCharX = findField(cXyhq, "xvkd", int.class, false);
            fCharY = findField(cXyhq, "xyhq", int.class, false);
            fCharCxSend = findField(cXyhq, "x9jw", int.class, false);
            fCharCySend = findField(cXyhq, "xo5j", int.class, false);
            fCharDir = findField(cXyhq, "xv4z", int.class, false);
            fCharStatus = findField(cXyhq, "x1oh", int.class, false);
            fCharHp = findField(cXyhq, "xyhq", long.class, false);
            fCharFlag = findField(cXyhq, "xvkd", boolean.class, false);

            fBotActive = findField(cXjx9, "x9xs", byte.class, false);
            fBotRole = findField(cXjx9, "x1oh", byte.class, false);
            fBotState = findField(cXjx9, "x3u4", byte.class, false);
            fProfileName = findField(cX6we, "x3u4", String.class, false);

            resolved = fActiveDuel != null && mGetBotChar != null && mGetBotState != null
                    && mGetScreen != null && fInvitePopup != null && fMapChars != null
                    && ctorPopup != null && mPopupShow != null && fPopupTimer != null
                    && mMyChar != null && mChatBubble != null && fCharId != null
                    && fCharX != null && fCharY != null && fCharStatus != null && fCharHp != null
                    && fBotActive != null && fBotRole != null && fBotState != null;
        } catch (Throwable ignored) {
            resolved = false;
        }
    }

    private static Field findField(Class<?> cls, String name, Class<?> type, boolean isStatic) {
        Field[] fields = cls.getDeclaredFields();
        for (int i = 0; i < fields.length; i++) {
            Field f = fields[i];
            if (!f.getName().equals(name)) continue;
            if (f.getType() != type) continue;
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) != isStatic) continue;
            f.setAccessible(true);
            return f;
        }
        return null;
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>[] params, Class<?> ret, boolean isStatic) {
        Method[] methods = cls.getDeclaredMethods();
        for (int i = 0; i < methods.length; i++) {
            Method m = methods[i];
            if (!m.getName().equals(name)) continue;
            if (m.getReturnType() != ret) continue;
            if (java.lang.reflect.Modifier.isStatic(m.getModifiers()) != isStatic) continue;
            Class<?>[] mp = m.getParameterTypes();
            if (mp.length != params.length) continue;
            boolean ok = true;
            for (int j = 0; j < mp.length; j++) {
                if (mp[j] != params[j]) {
                    ok = false;
                    break;
                }
            }
            if (!ok) continue;
            m.setAccessible(true);
            return m;
        }
        return null;
    }

    private static String pick(String[] arr) {
        return arr[RNG.nextInt(arr.length)];
    }

    private static void chat(Object ch, String msg) {
        if (ch == null || msg == null) return;
        try {
            mChatBubble.invoke(ch, msg);
        } catch (Throwable ignored) {}
    }

    private static void resetToIdle(long now, long cooldownMin, long cooldownSpan, boolean clearPopup) {
        if (clearPopup && lastInvitePopup != null) {
            try {
                Object scr = mGetScreen.invoke(null);
                if (scr != null && fInvitePopup.get(scr) == lastInvitePopup) {
                    fInvitePopup.set(scr, null);
                }
            } catch (Throwable ignored) {}
        }
        state = STATE_IDLE;
        activeBotId = -1;
        stateSince = 0L;
        chatTriggeredRun = false;
        lastInvitePopup = null;
        nextCheckAt = now + cooldownMin + RNG.nextInt((int) cooldownSpan + 1);
    }

    private static boolean isPlayerAlive(Object ch) throws Exception {
        if (ch == null) return false;
        int st = fCharStatus.getInt(ch);
        if (st == 5) return false;
        return fCharHp.getLong(ch) > 0L;
    }

    private static boolean isBotEligible(int botId) {
        if (botId <= 0) return false;
        try {
            Object bot = mGetBotChar.invoke(null, Integer.valueOf(botId));
            if (bot == null) return false;
            if (!isPlayerAlive(bot)) return false;
            if (fCharFlag != null && fCharFlag.getBoolean(bot)) return false;
            Object stObj = mGetBotState.invoke(null, Integer.valueOf(botId), Boolean.FALSE);
            if (stObj == null) return false;
            byte active = fBotActive.getByte(stObj);
            byte role = fBotRole.getByte(stObj);
            byte st = fBotState.getByte(stObj);
            if (active != 1) return false;
            if (role != 1 && role != 2) return false;
            if (st == 3) return false;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int findCandidateBot(Object player, boolean nearestOnly) {
        try {
            Object listObj = fMapChars.get(null);
            if (!(listObj instanceof Vector<?>)) return -1;
            Vector<?> chars = (Vector<?>) listObj;
            int px = fCharX.getInt(player);
            int n = chars.size();
            int bestId = -1;
            int bestDist = Integer.MAX_VALUE;
            int[] pool = nearestOnly ? null : new int[Math.min(n, 32)];
            int poolCount = 0;

            for (int i = 0; i < n; i++) {
                Object ch = chars.elementAt(i);
                if (ch == null || ch == player) continue;
                int id = fCharId.getInt(ch);
                if (!isBotEligible(id)) continue;
                int dx = Math.abs(px - fCharX.getInt(ch));
                if (nearestOnly) {
                    if (dx < bestDist) {
                        bestDist = dx;
                        bestId = id;
                    }
                } else {
                    if (dx <= 500 && poolCount < pool.length) {
                        pool[poolCount++] = id;
                    }
                }
            }
            if (nearestOnly) return bestId;
            if (poolCount <= 0) return -1;
            return pool[RNG.nextInt(poolCount)];
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static boolean isBusyForInvite() {
        try {
            if (fActiveDuel.get(null) != null) return true;
            if (fSpecialEvent != null && fSpecialEvent.get(null) != null) return true;
            if (mIsLanBusy != null && ((Boolean) mIsLanBusy.invoke(null)).booleanValue()) return true;
            if (mIsEventBusy != null && ((Boolean) mIsEventBusy.invoke(null)).booleanValue()) return true;
            return false;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static String getBotName(int botId, Object botChar) {
        try {
            if (mGetBotProfile != null && fProfileName != null) {
                Object prof = mGetBotProfile.invoke(null, Integer.valueOf(botId));
                if (prof != null) {
                    String n = (String) fProfileName.get(prof);
                    if (n != null && n.length() > 0) return n;
                }
            }
            if (botChar != null && fCharName != null) {
                String n = (String) fCharName.get(botChar);
                if (n != null && n.length() > 0) return n;
            }
        } catch (Throwable ignored) {}
        return "bot";
    }

    public static void tick(int currentMapId, long now) {
        try {
            lastNow = now;
            ensureInit();
            if (!resolved) return;

            if (currentMapId != lastMapId) {
                lastMapId = currentMapId;
                pendingChatTrigger = false;
                resetToIdle(now, 60000L, 60000L, false);
                return;
            }

            Object player = mMyChar.invoke(null);
            boolean blocked = isBusyForInvite() || !isPlayerAlive(player);
            if (blocked) {
                if (state != STATE_IDLE) {
                    resetToIdle(now, 60000L, 60000L, true);
                }
                return;
            }

            if (state == STATE_IDLE) {
                if (pendingChatTrigger) {
                    pendingChatTrigger = false;
                    int botId = findCandidateBot(player, true);
                    if (botId > 0) {
                        Object bot = mGetBotChar.invoke(null, Integer.valueOf(botId));
                        if (bot != null) {
                            activeBotId = botId;
                            state = STATE_APPROACHING;
                            stateSince = now;
                            chatTriggeredRun = true;
                            chat(bot, pick(ACCEPT_REQ_CHATS));
                        }
                    }
                    return;
                }
                idleTickCounter++;
                if (idleTickCounter % 10 != 0) return;
                if (now < nextCheckAt) return;
                if (RNG.nextInt(100) >= 30) {
                    nextCheckAt = now + 60000L + RNG.nextInt(60001);
                    return;
                }
                int botId = findCandidateBot(player, false);
                if (botId <= 0) {
                    nextCheckAt = now + 60000L + RNG.nextInt(60001);
                    return;
                }
                activeBotId = botId;
                state = STATE_APPROACHING;
                stateSince = now;
                chatTriggeredRun = false;
                return;
            }

            if (state == STATE_APPROACHING) {
                if (now - stateSince > 8000L || !isBotEligible(activeBotId)) {
                    resetToIdle(now, 60000L, 60000L, false);
                    return;
                }
                Object bot = mGetBotChar.invoke(null, Integer.valueOf(activeBotId));
                if (bot == null) {
                    resetToIdle(now, 60000L, 60000L, false);
                    return;
                }
                int px = fCharX.getInt(player);
                int py = fCharY.getInt(player);
                int bx = fCharX.getInt(bot);
                int by = fCharY.getInt(bot);
                int dx = px - bx;
                int absDx = Math.abs(dx);
                if (fCharDir != null) {
                    fCharDir.setInt(bot, dx >= 0 ? 1 : -1);
                }
                if (absDx > 50) {
                    int step = Math.min(12, absDx - 45);
                    int nx = bx + (dx > 0 ? step : -step);
                    if (mClampX != null) {
                        nx = ((Integer) mClampX.invoke(null, Integer.valueOf(nx))).intValue();
                    }
                    int ny = by;
                    if (mSnapGround != null) {
                        int g = ((Integer) mSnapGround.invoke(null, bot, Integer.valueOf(nx), Integer.valueOf(py))).intValue();
                        if (g >= 0) ny = g;
                    }
                    fCharX.setInt(bot, nx);
                    fCharY.setInt(bot, ny);
                    if (fCharCxSend != null) fCharCxSend.setInt(bot, nx);
                    if (fCharCySend != null) fCharCySend.setInt(bot, ny);
                    fCharStatus.setInt(bot, 2);
                    return;
                }
                fCharStatus.setInt(bot, 1);
                if (!chatTriggeredRun) {
                    chat(bot, pick(TAUNT_CHATS));
                }
                state = STATE_TAUNTING;
                stateSince = now;
                tauntDelayMs = 1500L + RNG.nextInt(1001);
                return;
            }

            if (state == STATE_TAUNTING) {
                if (!isBotEligible(activeBotId)) {
                    resetToIdle(now, 60000L, 60000L, false);
                    return;
                }
                Object bot = mGetBotChar.invoke(null, Integer.valueOf(activeBotId));
                if (bot == null) {
                    resetToIdle(now, 60000L, 60000L, false);
                    return;
                }
                int dx = fCharX.getInt(player) - fCharX.getInt(bot);
                if (fCharDir != null) {
                    fCharDir.setInt(bot, dx >= 0 ? 1 : -1);
                }
                fCharStatus.setInt(bot, 1);

                long elapsed = now - stateSince;
                if (elapsed < tauntDelayMs) return;

                Object scr = mGetScreen.invoke(null);
                if (scr == null) {
                    resetToIdle(now, 60000L, 60000L, false);
                    return;
                }
                if (fInvitePopup.get(scr) != null) {
                    if (elapsed > tauntDelayMs + 4000L) {
                        resetToIdle(now, 60000L, 60000L, false);
                    }
                    return;
                }

                String botName = getBotName(activeBotId, bot);
                String msg = botName + " muốn thách đấu với bạn.";
                xav5 yesCmd = new xav5("Đồng ý", INSTANCE, CMD_ACCEPT_PK, Integer.valueOf(activeBotId));
                xav5 dummyCmd = new xav5("", INSTANCE, CMD_NOOP, null);
                Object popup = ctorPopup.newInstance();
                mPopupShow.invoke(popup, msg, yesCmd, dummyCmd);
                fPopupTimer.setInt(popup, 20);
                fInvitePopup.set(scr, popup);
                lastInvitePopup = popup;
                state = STATE_INVITING;
                stateSince = now;
                return;
            }

            if (state == STATE_INVITING) {
                Object scr = mGetScreen.invoke(null);
                if (scr == null || fInvitePopup.get(scr) != lastInvitePopup) {
                    Object bot = mGetBotChar.invoke(null, Integer.valueOf(activeBotId));
                    if (bot != null && isPlayerAlive(bot)) {
                        chat(bot, pick(EXPIRE_CHATS));
                    }
                    resetToIdle(now, 180000L, 180000L, false);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void onPlayerChat(String text) {
        if (text == null) return;
        String s = text.trim().toLowerCase();
        if (s.length() == 0 || s.length() > 40) return;
        boolean matched = s.equals("pk")
                || s.equals("solo")
                || s.equals("ai pk")
                || s.equals("pk ko")
                || s.equals("solo ko")
                || s.equals("thách đấu")
                || s.equals("thach dau")
                || s.equals("giao hữu")
                || s.equals("giao huu")
                || s.startsWith("pk ")
                || s.endsWith(" pk")
                || s.contains(" pk ")
                || s.startsWith("solo ")
                || s.endsWith(" solo")
                || s.contains(" solo ")
                || s.contains("thách đấu")
                || s.contains("giao hữu");
        if (matched && state == STATE_IDLE) {
            pendingChatTrigger = true;
        }
    }

    public static void onDuelEnded(int botId, boolean playerWon, int mapId, long now) {
        if (botId <= 0) return;
        try {
            ensureInit();
            if (!resolved) return;
            if (mapId != lastMapId) return;
            Object bot = mGetBotChar.invoke(null, Integer.valueOf(botId));
            if (bot == null) return;
            if (playerWon) {
                chat(bot, pick(LOSE_CHATS));
                AdminMenu.queueBotCapsuleLeave(botId, mapId, now);
            } else {
                chat(bot, pick(WIN_CHATS));
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public void x3u4(int idAction, Object p) {
        try {
            if (idAction != CMD_ACCEPT_PK) return;
            if (!(p instanceof Integer)) return;
            int botId = ((Integer) p).intValue();
            long now = lastNow;
            resetToIdle(now, 180000L, 180000L, true);
            AdminMenu.acceptBotChallengeNow(botId, lastMapId, 0L);
        } catch (Throwable ignored) {}
    }
}
