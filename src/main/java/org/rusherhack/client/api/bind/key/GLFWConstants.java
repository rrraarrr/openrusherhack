package org.rusherhack.client.api.bind.key;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;

public final class GLFWConstants {
   public static final Int2ObjectMap<String[]> GAMEPAD_MAP = new Int2ObjectOpenHashMap();
   public static final String KEYBOARD_PREFIX = "KEY";
   public static final String MOUSE_PREFIX = "MOUSE";
   public static final String GAMEPAD_PREFIX = "GAMEPAD";
   public static final Int2ObjectMap<String[]> KEYBOARD_MAP = new Int2ObjectOpenHashMap();
   public static final Int2ObjectMap<String[]> MOUSE_MAP = new Int2ObjectOpenHashMap();

   public static int getKeyboardKey(String str) {
      String str2 = str.replace("_", "");
      ObjectIterator it = KEYBOARD_MAP.int2ObjectEntrySet().iterator();

      while (it.hasNext()) {
         String[] strings;
         Entry entry;
         int n = (strings = (String[])(entry = (Entry)it.next()).getValue()).length;

         for (int i = 0; i < n; i++) {
            String str3 = strings[i];
            String str4 = strings[i];
            if (str3.replace("_", "").equalsIgnoreCase(str2)) {
               return entry.getIntKey();
            }
         }
      }

      return -1;
   }

   public static int getMouseKey(String str) {
      String str2 = str.replace("_", "");
      ObjectIterator it = MOUSE_MAP.int2ObjectEntrySet().iterator();

      while (it.hasNext()) {
         String[] strings;
         Entry entry;
         int n = (strings = (String[])(entry = (Entry)it.next()).getValue()).length;

         for (int i = 0; i < n; i++) {
            String str3 = strings[i];
            String str4 = strings[i];
            if (str3.replace("_", "").equalsIgnoreCase(str2)) {
               return entry.getIntKey();
            }
         }
      }

      return -1;
   }

   public static String getKeyboardKeyString(int n, boolean flag) {
      String[] strings;
      if ((strings = (String[])KEYBOARD_MAP.get(n)) == null) {
         return getKeyboardKeyString(-1, flag);
      }

      String str = strings[0];
      return flag ? "KEY_" + str : str;
   }

   public static String getMouseKeyString(int n, boolean flag) {
      String str = ((String[])MOUSE_MAP.get(n))[0];
      return flag ? "MOUSE_" + str : str;
   }

   public static IKey fromLabel(String str) {
      String str2;
      if ((str2 = str.replace("_", "").toUpperCase()).startsWith("MOUSE")) {
         int n;
         if ((n = getMouseKey(str2.substring("MOUSE".length()))) != -1) {
            return new MouseKey(n);
         }
      } else {
         if (str2.startsWith("KEY")) {
            str2 = str2.substring("KEY".length());
         }

         int n2;
         if ((n2 = getKeyboardKey(str2)) != -1) {
            return new KeyboardKey(n2);
         }

         try {
            int n3 = Integer.parseInt(str2);
            return new KeyboardKey(n3);
         } catch (NumberFormatException e) {
         }
      }

      return NullKey.INSTANCE;
   }

   static {
      long[] longs = new long[]{
         7803874994655592761L,
         -1288785390492188606L,
         -692952652056624822L,
         9204391996553166857L,
         -2037291717945720782L,
         -2098984353307557557L,
         -277013575136968408L,
         7999203231035031623L,
         2556809076579238235L,
         7162133170404458808L,
         -5424321851197226707L,
         4531287877073502537L,
         1309134868231225398L,
         -7425125949357686458L,
         6957968360936046649L,
         -7504138796254887862L,
         -4616788989330849467L,
         -278435668873445366L,
         -4797664755248529111L,
         6895940602161004625L,
         2550944114052956209L,
         -6353181423142174412L,
         -8803988043976409049L,
         -351720451031957472L,
         4161817855215534167L,
         1174208801339867426L,
         8389762023352696838L,
         -7529521211160657842L,
         2749215502541783385L,
         -6747086600573812646L,
         9007391488887226711L,
         -4382382851274833913L,
         -7707896734881414854L,
         1042248877517832524L,
         8884940644133371983L,
         6081001185156792668L,
         9064914505573597443L,
         2809891759662825519L,
         7700630500620108045L,
         3355484487520616752L,
         -3804849125946556333L,
         5303186026645160028L,
         -8588585920729448286L,
         -7516399003739619260L,
         3241415052401574146L,
         4661456082273566726L,
         -7935503029174796197L,
         3466713111011000392L,
         5258502239164563763L,
         -4720576599160782545L,
         -6261655304992194279L,
         2407086658374598744L,
         -7399795666764955384L,
         -4793525175574331135L,
         -7734416895213829822L,
         1198662738805522724L,
         -4722317817557286751L,
         -2248779639927341048L,
         -617817078295953397L,
         -4038857391117172651L,
         -1447298558779719344L,
         3255863249370873949L,
         -6759405717829975798L,
         6952521968742564163L,
         -8506918771158417117L,
         8262762408800420108L,
         -2970073028823613138L,
         4304778238254645293L,
         -5531969730388164562L,
         -891540678419414773L,
         -3681215992660229802L,
         4633400260679434254L,
         -8066341287927742409L,
         9076788118757048395L,
         -3053027053675741140L,
         8926110757523816455L,
         -6786484846681128633L,
         3890128574941757703L,
         1329477448252784939L,
         1811895669657436208L,
         3245316454664372565L,
         7521970796093243672L,
         -7672852662194274291L,
         -2670114866513051566L,
         6597253999278162215L,
         -5096509949798776748L,
         -8000213609206513403L,
         6172828286024941868L,
         7014989338895188289L,
         -1122953941529657046L,
         3567946804437713156L,
         723312315583168822L,
         -3255109027343892384L,
         -2300115459871080166L,
         1807214601981395020L,
         8775448505985531973L,
         -7232308258801713140L,
         -2569996520258535368L,
         9202304526483193936L,
         -7464162430369660875L,
         -8970927624566079154L,
         -5167420813338476493L,
         4391411417991872805L,
         -3252189231266660293L,
         -6510175452907175601L,
         -3546963711648333763L,
         -3273745014995288012L,
         6193273773462913330L,
         2258906206443667800L,
         1256706331297972310L,
         -5355932489942564775L,
         -1525196380627271369L,
         7036189641065627913L,
         8962471684363780161L,
         -7689483424104447744L,
         6518382551294279974L,
         -7781943882324901560L,
         -8772933643719933606L,
         4611022141037478193L,
         -3970475073608875723L,
         -2174074447659532218L,
         873768120928436544L,
         -8466224136417443556L,
         -4073342143098257084L,
         -8989894621052010156L,
         -3253417875381157821L,
         9157500853580464390L,
         3154187638169141581L,
         -7589998113079689139L,
         3876148061256286281L
      };
      int n = (int)longs[23];
      KEYBOARD_MAP.put(n, new String[]{"SPACE"});
      Int2ObjectMap int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[22];
      String[] strings = new String[]{"APOSTROPHE", null, null, null};
      strings[1] = "QUOTE";
      strings[2] = "\"";
      strings[3] = "'";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[74];
      strings = new String[]{"COMMA", null, null};
      strings[1] = ",";
      strings[2] = "<";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[67];
      strings = new String[]{"MINUS", null};
      strings[1] = "-";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[68];
      strings = new String[]{"PERIOD", null, null};
      strings[1] = ".";
      strings[2] = ">";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[37];
      strings = new String[]{"SLASH", null, null};
      strings[1] = "/";
      strings[2] = "?";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[79];
      strings = new String[]{"0", null};
      strings[1] = ")";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[20];
      strings = new String[]{"1", null};
      strings[1] = "!";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[4];
      strings = new String[]{"2", null};
      strings[1] = "@";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[101];
      strings = new String[]{"3", null};
      strings[1] = "#";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[106];
      strings = new String[]{"4", null};
      strings[1] = "$";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[99];
      strings = new String[]{"5", null};
      strings[1] = "%";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[12];
      strings = new String[]{"6", null};
      strings[1] = "^";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[72];
      strings = new String[]{"7", null};
      strings[1] = "&";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[97];
      strings = new String[]{"8", null};
      strings[1] = "*";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[14];
      strings = new String[]{"9", null};
      strings[1] = "(";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[103];
      strings = new String[]{"SEMICOLON", null, null, null};
      strings[1] = "COLON";
      strings[2] = ";";
      strings[3] = ":";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[105];
      strings = new String[]{"EQUAL", null, null};
      strings[1] = "=";
      strings[2] = "+";
      int2ObjectMap.put(n, strings);
      n = (int)longs[113];
      KEYBOARD_MAP.put(n, new String[]{"A"});
      n = (int)longs[1];
      KEYBOARD_MAP.put(n, new String[]{"B"});
      n = (int)longs[125];
      KEYBOARD_MAP.put(n, new String[]{"C"});
      n = (int)longs[43];
      KEYBOARD_MAP.put(n, new String[]{"D"});
      n = (int)longs[95];
      KEYBOARD_MAP.put(n, new String[]{"E"});
      n = (int)longs[120];
      KEYBOARD_MAP.put(n, new String[]{"F"});
      n = (int)longs[7];
      KEYBOARD_MAP.put(n, new String[]{"G"});
      n = (int)longs[47];
      KEYBOARD_MAP.put(n, new String[]{"H"});
      n = (int)longs[129];
      KEYBOARD_MAP.put(n, new String[]{"I"});
      n = (int)longs[15];
      KEYBOARD_MAP.put(n, new String[]{"J"});
      n = (int)longs[73];
      KEYBOARD_MAP.put(n, new String[]{"K"});
      n = (int)longs[94];
      KEYBOARD_MAP.put(n, new String[]{"L"});
      n = (int)longs[128];
      KEYBOARD_MAP.put(n, new String[]{"M"});
      n = (int)longs[27];
      KEYBOARD_MAP.put(n, new String[]{"N"});
      n = (int)longs[34];
      KEYBOARD_MAP.put(n, new String[]{"O"});
      n = (int)longs[98];
      KEYBOARD_MAP.put(n, new String[]{"P"});
      n = (int)longs[19];
      KEYBOARD_MAP.put(n, new String[]{"Q"});
      n = (int)longs[83];
      KEYBOARD_MAP.put(n, new String[]{"R"});
      n = (int)longs[40];
      KEYBOARD_MAP.put(n, new String[]{"S"});
      n = (int)longs[85];
      KEYBOARD_MAP.put(n, new String[]{"T"});
      n = (int)longs[59];
      KEYBOARD_MAP.put(n, new String[]{"U"});
      n = (int)longs[109];
      KEYBOARD_MAP.put(n, new String[]{"V"});
      n = (int)longs[24];
      KEYBOARD_MAP.put(n, new String[]{"W"});
      n = (int)longs[51];
      KEYBOARD_MAP.put(n, new String[]{"X"});
      n = (int)longs[110];
      KEYBOARD_MAP.put(n, new String[]{"Y"});
      n = (int)longs[29];
      KEYBOARD_MAP.put(n, new String[]{"Z"});
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[46];
      strings = new String[]{"LEFT_BRACKET", null, null, null};
      strings[1] = "LBRACKET";
      strings[2] = "[";
      strings[3] = "{";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[41];
      strings = new String[]{"BACKSLASH", null, null};
      strings[1] = "\\";
      strings[2] = "|";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[61];
      strings = new String[]{"RIGHT_BRACKET", null, null, null};
      strings[1] = "RBRACKET";
      strings[2] = "]";
      strings[3] = "}";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[92];
      strings = new String[]{"GRAVE", null, null};
      strings[1] = "`";
      strings[2] = "~";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[114];
      strings = new String[]{"ESCAPE", null};
      strings[1] = "ESC";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[53];
      strings = new String[]{"ENTER", null};
      strings[1] = "RETURN";
      int2ObjectMap.put(n, strings);
      n = (int)longs[44];
      KEYBOARD_MAP.put(n, new String[]{"TAB"});
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[36];
      strings = new String[]{"BACKSPACE", null};
      strings[1] = "BACK";
      int2ObjectMap.put(n, strings);
      n = (int)longs[90];
      KEYBOARD_MAP.put(n, new String[]{"INSERT"});
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[86];
      strings = new String[]{"DELETE", null};
      strings[1] = "DEL";
      int2ObjectMap.put(n, strings);
      n = (int)longs[126];
      KEYBOARD_MAP.put(n, new String[]{"RIGHT"});
      n = (int)longs[77];
      KEYBOARD_MAP.put(n, new String[]{"LEFT"});
      n = (int)longs[52];
      KEYBOARD_MAP.put(n, new String[]{"DOWN"});
      n = (int)longs[112];
      KEYBOARD_MAP.put(n, new String[]{"UP"});
      n = (int)longs[62];
      KEYBOARD_MAP.put(n, new String[]{"PAGE_UP"});
      n = (int)longs[69];
      KEYBOARD_MAP.put(n, new String[]{"PAGE_DOWN"});
      n = (int)longs[65];
      KEYBOARD_MAP.put(n, new String[]{"HOME"});
      n = (int)longs[38];
      KEYBOARD_MAP.put(n, new String[]{"END"});
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[81];
      strings = new String[]{"CAPS_LOCK", null};
      strings[1] = "CAPS";
      int2ObjectMap.put(n, strings);
      n = (int)longs[50];
      KEYBOARD_MAP.put(n, new String[]{"SCROLL_LOCK"});
      n = (int)longs[93];
      KEYBOARD_MAP.put(n, new String[]{"NUM_LOCK"});
      n = (int)longs[122];
      KEYBOARD_MAP.put(n, new String[]{"PAUSE"});
      n = (int)longs[25];
      KEYBOARD_MAP.put(n, new String[]{"F1"});
      n = (int)longs[64];
      KEYBOARD_MAP.put(n, new String[]{"F2"});
      n = (int)longs[55];
      KEYBOARD_MAP.put(n, new String[]{"F3"});
      n = (int)longs[102];
      KEYBOARD_MAP.put(n, new String[]{"F4"});
      n = (int)longs[115];
      KEYBOARD_MAP.put(n, new String[]{"F5"});
      n = (int)longs[84];
      KEYBOARD_MAP.put(n, new String[]{"F6"});
      n = (int)longs[6];
      KEYBOARD_MAP.put(n, new String[]{"F7"});
      n = (int)longs[18];
      KEYBOARD_MAP.put(n, new String[]{"F8"});
      n = (int)longs[89];
      KEYBOARD_MAP.put(n, new String[]{"F9"});
      n = (int)longs[78];
      KEYBOARD_MAP.put(n, new String[]{"F10"});
      n = (int)longs[87];
      KEYBOARD_MAP.put(n, new String[]{"F11"});
      n = (int)longs[10];
      KEYBOARD_MAP.put(n, new String[]{"F12"});
      n = (int)longs[66];
      KEYBOARD_MAP.put(n, new String[]{"F13"});
      n = (int)longs[49];
      KEYBOARD_MAP.put(n, new String[]{"F14"});
      n = (int)longs[39];
      KEYBOARD_MAP.put(n, new String[]{"F15"});
      n = (int)longs[118];
      KEYBOARD_MAP.put(n, new String[]{"F16"});
      n = (int)longs[107];
      KEYBOARD_MAP.put(n, new String[]{"F17"});
      n = (int)longs[48];
      KEYBOARD_MAP.put(n, new String[]{"F18"});
      n = (int)longs[21];
      KEYBOARD_MAP.put(n, new String[]{"F19"});
      n = (int)longs[119];
      KEYBOARD_MAP.put(n, new String[]{"F20"});
      n = (int)longs[91];
      KEYBOARD_MAP.put(n, new String[]{"F21"});
      n = (int)longs[111];
      KEYBOARD_MAP.put(n, new String[]{"F22"});
      n = (int)longs[9];
      KEYBOARD_MAP.put(n, new String[]{"F23"});
      n = (int)longs[0];
      KEYBOARD_MAP.put(n, new String[]{"F24"});
      n = (int)longs[32];
      KEYBOARD_MAP.put(n, new String[]{"F25"});
      n = (int)longs[121];
      KEYBOARD_MAP.put(n, new String[]{"KP_0"});
      n = (int)longs[88];
      KEYBOARD_MAP.put(n, new String[]{"KP_1"});
      n = (int)longs[54];
      KEYBOARD_MAP.put(n, new String[]{"KP_2"});
      n = (int)longs[63];
      KEYBOARD_MAP.put(n, new String[]{"KP_3"});
      n = (int)longs[123];
      KEYBOARD_MAP.put(n, new String[]{"KP_4"});
      n = (int)longs[16];
      KEYBOARD_MAP.put(n, new String[]{"KP_5"});
      n = (int)longs[13];
      KEYBOARD_MAP.put(n, new String[]{"KP_6"});
      n = (int)longs[76];
      KEYBOARD_MAP.put(n, new String[]{"KP_7"});
      n = (int)longs[116];
      KEYBOARD_MAP.put(n, new String[]{"KP_8"});
      n = (int)longs[11];
      KEYBOARD_MAP.put(n, new String[]{"KP_9"});
      n = (int)longs[2];
      KEYBOARD_MAP.put(n, new String[]{"KP_DECIMAL"});
      n = (int)longs[5];
      KEYBOARD_MAP.put(n, new String[]{"KP_DIVIDE"});
      n = (int)longs[33];
      KEYBOARD_MAP.put(n, new String[]{"KP_MULTIPLY"});
      n = (int)longs[127];
      KEYBOARD_MAP.put(n, new String[]{"KP_SUBTRACT"});
      n = (int)longs[100];
      KEYBOARD_MAP.put(n, new String[]{"KP_ADD"});
      n = (int)longs[104];
      KEYBOARD_MAP.put(n, new String[]{"KP_ENTER"});
      n = (int)longs[60];
      KEYBOARD_MAP.put(n, new String[]{"KP_EQUAL"});
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[124];
      strings = new String[]{"LEFT_SHIFT", null};
      strings[1] = "LSHIFT";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[80];
      strings = new String[]{"LEFT_CONTROL", null};
      strings[1] = "LCTRL";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[70];
      strings = new String[]{"LEFT_ALT", null};
      strings[1] = "LALT";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[30];
      strings = new String[]{"LEFT_SUPER", null, null};
      strings[1] = "WINDOWS";
      strings[2] = "LWIN";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[108];
      strings = new String[]{"RIGHT_SHIFT", null};
      strings[1] = "RSHIFT";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[28];
      strings = new String[]{"RIGHT_CONTROL", null};
      strings[1] = "RCTRL";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[117];
      strings = new String[]{"RIGHT_ALT", null};
      strings[1] = "RALT";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = KEYBOARD_MAP;
      n = (int)longs[8];
      strings = new String[]{"RIGHT_SUPER", null};
      strings[1] = "RWIN";
      int2ObjectMap.put(n, strings);
      n = (int)longs[35];
      KEYBOARD_MAP.put(n, new String[]{"MENU"});
      n = (int)longs[56];
      KEYBOARD_MAP.put(n, new String[]{"WORLD_1"});
      n = (int)longs[42];
      KEYBOARD_MAP.put(n, new String[]{"WORLD_2"});
      KEYBOARD_MAP.put(-1, new String[]{"UNKNOWN"});
      int2ObjectMap = MOUSE_MAP;
      strings = new String[]{"1", null};
      strings[1] = "LEFT";
      int2ObjectMap.put(0, strings);
      int2ObjectMap = MOUSE_MAP;
      strings = new String[]{"2", null};
      strings[1] = "RIGHT";
      int2ObjectMap.put(1, strings);
      int2ObjectMap = MOUSE_MAP;
      strings = new String[]{"3", null};
      strings[1] = "MIDDLE";
      int2ObjectMap.put(2, strings);
      MOUSE_MAP.put(3, new String[]{"4"});
      MOUSE_MAP.put(4, new String[]{"5"});
      MOUSE_MAP.put(5, new String[]{"6"});
      n = (int)longs[26];
      MOUSE_MAP.put(n, new String[]{"7"});
      n = (int)longs[75];
      MOUSE_MAP.put(n, new String[]{"8"});
      int2ObjectMap = GAMEPAD_MAP;
      strings = new String[]{"A", null};
      strings[1] = "CROSS";
      int2ObjectMap.put(0, strings);
      int2ObjectMap = GAMEPAD_MAP;
      strings = new String[]{"B", null};
      strings[1] = "CIRCLE";
      int2ObjectMap.put(1, strings);
      int2ObjectMap = GAMEPAD_MAP;
      strings = new String[]{"X", null};
      strings[1] = "SQUARE";
      int2ObjectMap.put(2, strings);
      int2ObjectMap = GAMEPAD_MAP;
      strings = new String[]{"Y", null};
      strings[1] = "TRIANGLE";
      int2ObjectMap.put(3, strings);
      int2ObjectMap = GAMEPAD_MAP;
      strings = new String[]{"LEFT_BUMPER", null};
      strings[1] = "LB";
      int2ObjectMap.put(4, strings);
      int2ObjectMap = GAMEPAD_MAP;
      strings = new String[]{"RIGHT_BUMPER", null};
      strings[1] = "RB";
      int2ObjectMap.put(5, strings);
      int2ObjectMap = GAMEPAD_MAP;
      n = (int)longs[45];
      strings = new String[]{"BACK", null};
      strings[1] = "SELECT";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = GAMEPAD_MAP;
      n = (int)longs[31];
      strings = new String[]{"START", null};
      strings[1] = "OPTIONS";
      int2ObjectMap.put(n, strings);
      n = (int)longs[57];
      GAMEPAD_MAP.put(n, new String[]{"GUIDE"});
      int2ObjectMap = GAMEPAD_MAP;
      n = (int)longs[3];
      strings = new String[]{"LEFT_THUMB", null};
      strings[1] = "LTHUMB";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = GAMEPAD_MAP;
      n = (int)longs[17];
      strings = new String[]{"RIGHT_THUMB", null};
      strings[1] = "RTHUMB";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = GAMEPAD_MAP;
      n = (int)longs[58];
      strings = new String[]{"DPAD_UP", null};
      strings[1] = "DPAD_UP";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = GAMEPAD_MAP;
      n = (int)longs[96];
      strings = new String[]{"DPAD_RIGHT", null};
      strings[1] = "DPAD_RIGHT";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = GAMEPAD_MAP;
      n = (int)longs[82];
      strings = new String[]{"DPAD_DOWN", null};
      strings[1] = "DPAD_DOWN";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = GAMEPAD_MAP;
      n = (int)longs[71];
      strings = new String[]{"DPAD_LEFT", null};
      strings[1] = "DPAD_LEFT";
      int2ObjectMap.put(n, strings);
      int2ObjectMap = GAMEPAD_MAP;
      strings = new String[]{"LEFT_X", null};
      strings[1] = "LX";
      int2ObjectMap.put(0, strings);
      int2ObjectMap = GAMEPAD_MAP;
      strings = new String[]{"LEFT_Y", null};
      strings[1] = "LY";
      int2ObjectMap.put(1, strings);
      int2ObjectMap = GAMEPAD_MAP;
      strings = new String[]{"RIGHT_X", null};
      strings[1] = "RX";
      int2ObjectMap.put(2, strings);
      int2ObjectMap = GAMEPAD_MAP;
      strings = new String[]{"RIGHT_Y", null};
      strings[1] = "RY";
      int2ObjectMap.put(3, strings);
      int2ObjectMap = GAMEPAD_MAP;
      strings = new String[]{"LEFT_TRIGGER", null};
      strings[1] = "LT";
      int2ObjectMap.put(4, strings);
      int2ObjectMap = GAMEPAD_MAP;
      strings = new String[]{"RIGHT_TRIGGER", null};
      strings[1] = "RT";
      int2ObjectMap.put(5, strings);
   }
}
