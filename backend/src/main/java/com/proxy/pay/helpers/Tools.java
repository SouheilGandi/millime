package com.proxy.pay.helpers;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.github.kokorin.jaffree.ffmpeg.FFmpeg;
import com.github.kokorin.jaffree.ffmpeg.UrlInput;
import com.github.kokorin.jaffree.ffmpeg.UrlOutput;
import com.proxy.pay.config.Constantes;

import net.lingala.zip4j.ZipFile;
import net.minidev.json.JSONArray;
import net.minidev.json.JSONValue;

import com.xuggle.mediatool.IMediaViewer;
import com.xuggle.mediatool.IMediaWriter;
import com.xuggle.mediatool.ToolFactory;

import javax.imageio.ImageIO;

import org.apache.commons.text.CharacterPredicates;
import org.apache.commons.text.RandomStringGenerator;

import java.awt.image.BufferedImage;
import java.io.File;



import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import static com.xuggle.xuggler.Global.DEFAULT_TIME_UNIT;
import static java.util.concurrent.TimeUnit.MILLISECONDS;

public class Tools {
    /**
     * Returns a list of files from the specified directory that match the given regular expression.
     *
     * @param directoryPath the path of the directory
     * @param regex         the regular expression to match file names
     * @return a list of matching files
     */
    public static List<File> getFilesMatchingRegex(String directoryPath, String regex) {
        List<File> matchingFiles = new ArrayList<>();
        File directory = new File(directoryPath);

        // Ensure the directory exists and is indeed a directory
        if (directory.exists() && directory.isDirectory()) {
            Pattern pattern = Pattern.compile(regex);

            // Filter files based on the regex
            File[] files = directory.listFiles(file -> file.isFile() && pattern.matcher(file.getName()).matches());
            if (files != null) {
                for (File file : files) {
                    matchingFiles.add(file);
                }
            }
        } else {
            System.err.println("Invalid directory: " + directoryPath);
        }

        return matchingFiles;
    }


     /**
     * Moves a file to a destination directory.
     *
     * @param sourceFilePath      the path of the source file
     * @param destinationDirPath  the path of the destination directory
     * @throws IOException if an I/O error occurs
     */
    public static void moveFile(String sourceFilePath, String destinationDirPath) throws IOException {
        Path sourcePath = Path.of(sourceFilePath);
        Path destinationPath = Path.of(destinationDirPath).resolve(sourcePath.getFileName());

        // Create the destination directory if it doesn't exist
        Files.createDirectories(destinationPath.getParent());

        // Move the file
        Files.move(sourcePath, destinationPath, StandardCopyOption.REPLACE_EXISTING);

        System.out.println("File moved to: " + destinationPath);
    }



    public static Map<String, String> convertToMapStringString(Map<String, Object> map) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (entry.getValue() != null) {
                result.put(entry.getKey(), entry.getValue().toString());
            } else {
                result.put(entry.getKey(), null);
            }
        }
        return result;
    }

    public static String findFirstNonNullAndNotEmpty(String... strings) {
        for (String str : strings) {
            if (str != null && !str.isEmpty() && !str.trim().isEmpty()) {
                return str;
            }
        }
        return ""; // Retourne null si aucune chaîne n'est non nulle et non vide
    }
    public static Object findFirstNonNullObject(Object... objects) {
        for (Object obj : objects) {
            if (obj != null ) {
                return obj;
            }
        }
        return ""; // Retourne null si aucune chaîne n'est non nulle et non vide
    }

    public static void unzipFolderZip4j(Path source, Path target)
            throws IOException {

        if (Files.exists(source, LinkOption.NOFOLLOW_LINKS))
            if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {

                new ZipFile(source.toFile()).extractAll(target.toString());
            } else {

                Files.createDirectories(target);

                new ZipFile(source.toFile()).extractAll(target.toString());
            }

    }

    public static class XuggleImages2Video implements Callable<String> {
        private String codeId;
        private String numId;
        private String role;

        public XuggleImages2Video(String codeId, String numId, String role) {
            this.codeId = codeId;
            this.numId = numId;
            this.role = role;
        }

        public String call() throws Exception {
            // process(notif,true);
            // notificationRepository.save(notif);

            long nextFrameTime = 0;

            // video parameters

            final int videoStreamIndex = 0;
            final int videoStreamId = 0;
            final long frameRate = DEFAULT_TIME_UNIT.convert(1000, MILLISECONDS);
            final int width = 320;
            final int height = 200;

            // audio parameters

            final int audioStreamIndex = 1;
            final int audioStreamId = 0;
            final int channelCount = 1;
            final int sampleRate = 44100; // Hz
            final int sampleCount = 1000;

            Path p = Path.of("wdocuments", codeId, numId, role, "proof.mp4");

            if (Files.exists(p, LinkOption.NOFOLLOW_LINKS))
                return "exists";

            try {

                // writer.addListener(ToolFactory.makeViewer(
                // IMediaViewer.Mode.VIDEO_ONLY, true,
                // javax.swing.WindowConstants.EXIT_ON_CLOSE));

                // writer.addAudioStream(audioStreamIndex, audioStreamId, channelCount,
                // sampleRate);

                List<Path> filepaths = new ArrayList<>();

                BufferedImage frame;
                File dir = new File("./wdocuments/" + codeId + "/" + numId + "/" + role + "/");

                try (Stream<Path> filepath = Files.walk(dir.toPath())) {

                    filepaths = filepath.filter(Files::isRegularFile)
                            .sorted((o1, o2) -> o1.getFileName().toString().compareTo(o2.getFileName().toString()))
                            .collect(Collectors.toList()); // filepath.toArray(Path[]::new);
                }

                final IMediaWriter writer = ToolFactory.makeWriter(p.toString());

                writer.addVideoStream(videoStreamIndex, videoStreamId, width, height);

                for (Path pth : filepaths) {
                    if (Files.exists(pth, LinkOption.NOFOLLOW_LINKS) && Files.isRegularFile(pth)) {
                        frame = ImageIO.read(pth.toFile());
                        writer.encodeVideo(videoStreamIndex, frame, nextFrameTime, DEFAULT_TIME_UNIT);
                        nextFrameTime += frameRate;
                    }

                    /*
                     * short[] samples = new short[];
                     * writer.encodeAudio(audioStreamIndex, samples, clock, DEFAULT_TIME_UNIT);
                     * totalSampleCount += sampleCount;
                     */
                }
                writer.close();

            } catch (Exception e) {
                e.printStackTrace();
            }

            return "Succé";
        }
    }

        public static boolean isMultipleAndBelowMax(BigDecimal number, int x, int max) {
            // Convertir x et max en BigDecimal
            BigDecimal xBigDecimal = BigDecimal.valueOf(x);
            BigDecimal maxBigDecimal = BigDecimal.valueOf(max);
    
            // Vérifier si le nombre est un multiple de x
            boolean isMultiple = number.remainder(xBigDecimal).compareTo(BigDecimal.ZERO) == 0;
    
            // Vérifier si le nombre est inférieur à max
            boolean isBelowMax = number.compareTo(maxBigDecimal) < 0;
    
            return isMultiple && isBelowMax;
        }

        

    public static int getRandomNumber(int min, int max) {
        return (int) ((Math.random() * (max - min)) + min);
    }

    public static class TaskFfmmpeg implements Callable<String> {
        private TaskFfmmpeg notif;
        private String codeId;
        private String numId;

        public TaskFfmmpeg(String codeId, String numId) {
            this.codeId = codeId;
            this.numId = numId;
        }

        private boolean checkExistance() {
            return false;
        }

        public String call() throws Exception {
            // process(notif,true);
            // notificationRepository.save(notif);

            return "Succé";
        }

        public static synchronized Path getArtifact(String resolution, int fps, int samplerate, String format,
                int duration) {
            FFmpeg ffmpeg = FFmpeg.atPath();
            String filename = "";
            int cutDuration = 5;
            int extraDuration = duration + 2 * cutDuration;
            // String pixelFormat = null;
            if (resolution != null) {
                filename += resolution + "_" + fps + "fps";
                ffmpeg.addInput(UrlInput.fromUrl("testsrc=s=" + resolution + ":r=" + fps + ":d=" + extraDuration)
                        .setFormat("lavfi")).addArguments("-preset", "ultrafast");
                // pixelFormat = "yuv420";
            }
            if (samplerate >= 0) {
                if (!filename.isEmpty()) {
                    filename += "_";
                }
                filename += samplerate + "hz";
                ffmpeg.addInput(UrlInput.fromUrl("anoisesrc=r=" + samplerate + ":d=" + extraDuration + ":a=0.5")
                        .setFormat("lavfi"));
            }
            filename += "_" + duration + "s." + format;
            Path result = getSamplePath(filename);
            if (!Files.exists(result)) {
                ffmpeg.addOutput(UrlOutput.toPath(result).setPosition(cutDuration, TimeUnit.SECONDS)
                        .setDuration(duration, TimeUnit.SECONDS)).execute();
            }
            return result;
        }

        public static synchronized Path getSamplePath(String name) {
            try {
                Path artifacts = Paths.get(".artifacts");
                Files.createDirectories(artifacts);
                return artifacts.resolve(name);
            } catch (IOException e) {
                throw new RuntimeException("Failed to get sample path", e);
            }
        }

    }

    public static Double formatNumber(Double value, int numberDigits) {

        switch (numberDigits) {
            case 2:
                return Math.floor(value * 100) / 100;
            case 3:
                return Math.floor(value * 1000) / 1000;
            case 5:
                return Math.floor(value * 100000) / 100000;
            default:
                return Math.floor(value * 1000) / 1000;
        }
    }

    public static Float formatNumber(Float value, int numberDigits) {

        Double d;

        switch (numberDigits) {
            case 2:
                d = Math.floor(value.doubleValue() * 100) / 100;
                return d.floatValue();

            case 3:
                d = Math.floor(value.doubleValue() * 1000) / 1000;
                return d.floatValue();
            case 5:
                d = Math.floor(value.doubleValue() * 100000) / 100000;
                return d.floatValue();
            default:
                d = Math.floor(value.doubleValue() * 1000) / 1000;
                return d.floatValue();
        }
    }

    public static Double strToScaledDouble(String str, int scale) {
		String cleanStr = str.replace(',', '.');
		BigDecimal bd = BigDecimal.valueOf(Double.valueOf(cleanStr));
		bd = bd.setScale(scale, RoundingMode.HALF_UP);
		return bd.doubleValue();
	}
    public static boolean isNumericValue(String strNum) {
		Pattern pattern = Pattern.compile("^\\d+(\\.\\d+)?(E\\d+)?$");
		if (strNum == null) {
			return false;
		}
		String cleanStr = strNum.replace(',', '.');

		return pattern.matcher(cleanStr).matches();
	}

public static class JsonFloatSerializer extends JsonSerializer<Float> {

	int places = 3;

	@Override
	public void serialize(Float value, JsonGenerator jgen, SerializerProvider provider) throws IOException {
		if (null == value) {
			jgen.writeNull();
		} else {

			BigDecimal bd = BigDecimal.valueOf(value.doubleValue());
			bd = bd.setScale(places, RoundingMode.HALF_UP);
			jgen.writeNumber(bd.doubleValue());
		}
	}
}

public static String join(Object[] array, String separator, int startIndex, int endIndex) {
    if (array == null) {
        return null;
    }
    if (separator == null) {
        separator = "";
    }

    // endIndex - startIndex > 0:   Len = NofStrings *(len(firstString) + len(separator))
    //           (Assuming that all Strings are roughly equally long)
    int bufSize = (endIndex - startIndex);
    if (bufSize <= 0) {
        return "";
    }

    bufSize *= ((array[startIndex] == null ? 16 : array[startIndex].toString().length())
                    + separator.length());

    StringBuffer buf = new StringBuffer(bufSize);

    for (int i = startIndex; i < endIndex; i++) {
        if (i > startIndex) {
            buf.append(separator);
        }
        if (array[i] != null) {
            buf.append(array[i]);
        }
    }
    return buf.toString();
    
}

public static String insertSeparatorAtIndex(String input, int[] indices, String separator) {
    if (input == null || indices == null || separator == null) {
        throw new IllegalArgumentException("Les paramètres ne doivent pas être nuls.");
    }

    // Vérifiez que les indices sont valides
    for (int index : indices) {
        if (index < 0 || index > input.length()) {
            throw new IllegalArgumentException("Un ou plusieurs indices sont hors des limites de la chaîne.");
        }
    }

    // Triez les indices dans l'ordre croissant pour garantir un bon déroulement de l'insertion.
    Arrays.sort(indices);

    StringBuilder result = new StringBuilder(input);

    // Parcourez les indices et insérez le séparateur à chaque position.
    for (int i = indices.length - 1; i >= 0; i--) {
        result.insert(indices[i], separator);
    }

    return result.toString();
}

public static <T> List<T> jsonStringToList(String jsonString, Class<T> elementType) {
    List<T> resultList = new ArrayList<>();

    Object parsedObject = JSONValue.parse(jsonString);
    if (parsedObject instanceof JSONArray) {
        JSONArray jsonArray = (JSONArray) parsedObject;

        for (Object element : jsonArray) {
            T typedElement = JSONValue.parse(JSONValue.toJSONString(element), elementType);
            resultList.add(typedElement);
        }
    }

    return resultList;
}

public static <T> String listToJsonString(List<T> objects) {
    JSONArray jsonArray = new JSONArray();
    
    for (T object : objects) {
        jsonArray.add(object);
    }

    return JSONValue.toJSONString(jsonArray);
}

public static String formatAsFixed(double number, int fractionDigits) {
    if (fractionDigits < 0) {
        throw new IllegalArgumentException("Fraction digits must be non-negative");
    }

    String pattern = "0";
    if (fractionDigits > 0) {
        pattern += ".";
        for (int i = 0; i < fractionDigits; i++) {
            pattern += "0";
        }
    }

    DecimalFormat decimalFormat = new DecimalFormat(pattern);
    return decimalFormat.format(number);
}


    // Method to generate password with a default length
    public static String generatePassword(int... length) {
        // Set the default length
        int passwordLength = 8; // Default length
        if (length.length > 0) {
            passwordLength = length[0];
        }
        
        // Check if the length is sufficient to meet the requirements
        if (passwordLength < 3) {
            throw new IllegalArgumentException("Password length must be at least 3 to include special char, digit, and capital letter.");
        }
        
        // Character sets
        String upperCaseLetters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowerCaseLetters = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String specialCharacters = "!@#$%^&*()-_=+[]{}|;:'\",.<>?/`~";
        
        // Create a random generator
        Random random = new Random();
        
        // Ensure at least one of each required character type
        char upperCaseChar = upperCaseLetters.charAt(random.nextInt(upperCaseLetters.length()));
        char digitChar = digits.charAt(random.nextInt(digits.length()));
        char specialChar = specialCharacters.charAt(random.nextInt(specialCharacters.length()));
        
        // Fill the rest of the password
        ArrayList<Character> passwordChars = new ArrayList<>();
        passwordChars.add(upperCaseChar);
        passwordChars.add(digitChar);
        passwordChars.add(specialChar);
        
        // Combine all possible characters
        String allCharacters = upperCaseLetters + lowerCaseLetters + digits + specialCharacters;
        
        for (int i = 3; i < passwordLength; i++) {
            passwordChars.add(allCharacters.charAt(random.nextInt(allCharacters.length())));
        }
        
        // Shuffle the list to avoid predictable patterns
        Collections.shuffle(passwordChars);
        
        // Convert the list of characters into a string
        StringBuilder password = new StringBuilder();
        for (char ch : passwordChars) {
            password.append(ch);
        }
        
        return password.toString();
    }

//////////////////////




public static class DateTimeUtil {                  
    // Default pattern                             20240514165846834
    private static final String DEFAULT_PATTERN = "yyyyMMddHHmmssSSSn";
    public static final String DEFAULT_PATTERN2 = "yyyyMMddHHmmssSSS";
    

    // Default time zone, replace with your application's default time zone
    private static final String DEFAULT_TIME_ZONE = Constantes.DEFAULT_TZ;

    // public static LocalDate zonedFormatted2LocalDate(String strZonedDate){
    //     if (strZonedDate!= null) {
    //         return ZonedDateTime.parse(
    //             strZonedDate,
    //             DateTimeFormatter.ISO_DATE_TIME).withZoneSameInstant(ZoneId.of(Constantes.DEFAULT_TZ)).toLocalDate();
    //     } else  return null;
    // }


    public static LocalDate zonedFormatted2LocalDate(String strZonedDate) {
        if (strZonedDate != null) {
            try {
                // Attempt to parse with zone information
                return ZonedDateTime.parse(strZonedDate, DateTimeFormatter.ISO_DATE_TIME)
                        .withZoneSameInstant(ZoneId.of(Constantes.DEFAULT_TZ))
                        .toLocalDate();
            } catch (DateTimeParseException e) {
                // Handle case without zone info
                LocalDateTime localDateTime = LocalDateTime.parse(strZonedDate, DateTimeFormatter.ISO_DATE_TIME);
                return localDateTime.atZone(ZoneId.of(Constantes.DEFAULT_TZ)).toLocalDate();
            }
        }
        return null;
    }
    

    // Method to format LocalDateTime to string, with optional pattern and time zone
    public static String formatDateTime(LocalDateTime dateTime, String pattern, String timeZone) {
        if (pattern == null || pattern.isEmpty()) {
            pattern = DEFAULT_PATTERN;
        }
        if (timeZone == null || timeZone.isEmpty()) {
            timeZone = DEFAULT_TIME_ZONE;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern).withZone(ZoneId.of(timeZone));
        return formatter.format(dateTime.atZone(ZoneId.of(timeZone)));
    }

    // Overloaded method with default pattern and time zone
    public static String formatDateTime(LocalDateTime dateTime) {
        return formatDateTime(dateTime, DEFAULT_PATTERN, DEFAULT_TIME_ZONE);
    }

    // Method to parse string to LocalDateTime, with optional pattern and time zone
    public static LocalDateTime parseDateTime(String dateTimeString, String pattern, String timeZone) {
        if (pattern == null || pattern.isEmpty()) {
            pattern = DEFAULT_PATTERN;
        }
        if (timeZone == null || timeZone.isEmpty()) {
            timeZone = DEFAULT_TIME_ZONE;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern).withZone(ZoneId.of(timeZone));
        try {
            ZonedDateTime zonedDateTime = ZonedDateTime.parse(dateTimeString, formatter);
            return zonedDateTime.toLocalDateTime();
        } catch (DateTimeParseException e) {
            System.err.println("Invalid date-time string: " + dateTimeString);
            throw e;  // Re-throwing the exception or handle it as needed
        }
    }

    // Overloaded method with default pattern and time zone
    public static LocalDateTime parseDateTime(String dateTimeString) {
        return parseDateTime(dateTimeString, DEFAULT_PATTERN, DEFAULT_TIME_ZONE);
    }
        // Overloaded method with default time zone
    public static LocalDateTime parseDateTime(String dateTimeString,String pattern) {
        if (pattern == null || pattern.isEmpty()) {
            pattern = DEFAULT_PATTERN;
        }
            return parseDateTime(dateTimeString, pattern, DEFAULT_TIME_ZONE);
    }


     // Function to get the current date in JJMMAAAA format
    public static String getCurrentDateInJJMMAAAA() {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("ddMMyyyy");
        return LocalDate.now(ZoneId.of(Constantes.DEFAULT_TZ)).format(dateFormatter);
    }

    // Function to get the current time in HHMNSS format
    public static String getCurrentTimeInHHMNSS() {
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HHmmss");
        return LocalTime.now(ZoneId.of(Constantes.DEFAULT_TZ)).format(timeFormatter);
    }
    public static void exampleMain(String[] args) {
        // Example usage
        LocalDateTime now = LocalDateTime.now(ZoneId.of(DEFAULT_TIME_ZONE));
        
        // Format using default pattern and default time zone
        String formattedDateTime = formatDateTime(now);
        System.out.println("Formatted DateTime (default pattern and time zone): " + formattedDateTime);
        
        // Format using custom pattern and default time zone
        String customFormattedDateTime = formatDateTime(now, "yyyy-MM-dd HH:mm:ss", DEFAULT_TIME_ZONE);
        System.out.println("Formatted DateTime (custom pattern): " + customFormattedDateTime);
        
        // Parse using default pattern and default time zone
        LocalDateTime parsedDateTime = parseDateTime(formattedDateTime);
        System.out.println("Parsed DateTime (default pattern and time zone): " + parsedDateTime);
        
        // Parse using custom pattern and default time zone
        String dateTimeString = "2024-05-14 16:58:46";
        LocalDateTime customParsedDateTime = parseDateTime(dateTimeString, "yyyy-MM-dd HH:mm:ss", DEFAULT_TIME_ZONE);
        System.out.println("Parsed DateTime (custom pattern): " + customParsedDateTime);
    }
}




/**
     * Extracts the last N characters of the given string.
     * 
     * @param str The input string.
     * @param n The number of characters to extract from the end.
     * @return The last N characters of the string.
     */
    public static String getLastNChars(String str, int n) {
        if (str == null || str.isEmpty() || n <= 0) {
            return "";
        }
        int length = str.length();
        if (length <= n) {
            return str;
        } else {
            return str.substring(length - n);
        }
    }

    
    public static class WalletFieldExtractor {
    
        // Constants for field start positions and lengths
        public static final int SWITCH_CODE_START = 0;
        public static final int SWITCH_CODE_LENGTH = 1;
    
        public static final int INSTITUTION_CODE_START = 1;
        public static final int INSTITUTION_CODE_LENGTH = 3;
    
        public static final int WALLET_TYPE_START = 4;
        public static final int WALLET_TYPE_LENGTH = 2;
    
        public static final int ACCOUNTING_CODE_START = 6;
        public static final int ACCOUNTING_CODE_LENGTH = 3;
    
        public static final int ACCOUNT_LEVEL_START = 9;
        public static final int ACCOUNT_LEVEL_LENGTH = 1;
    
        public static final int INTERNAL_WALLET_NUMBER_START = 10;
        public static final int INTERNAL_WALLET_NUMBER_LENGTH = 8;
    
        public static final int CHECK_DIGIT_START = 18;
        public static final int CHECK_DIGIT_LENGTH = 1;
    
        // Enum for field names
        public enum WalletField {
            SWITCH_CODE,
            INSTITUTION_CODE,
            WALLET_TYPE,
            ACCOUNTING_CODE,
            ACCOUNT_LEVEL,
            INTERNAL_WALLET_NUMBER,
            CHECK_DIGIT
        }
    
        // Mapping of field names to their start positions and lengths
        private static final Map<WalletField, int[]> FIELD_POSITIONS = new EnumMap<>(WalletField.class);
    
        static {
            FIELD_POSITIONS.put(WalletField.SWITCH_CODE, new int[]{SWITCH_CODE_START, SWITCH_CODE_LENGTH});
            FIELD_POSITIONS.put(WalletField.INSTITUTION_CODE, new int[]{INSTITUTION_CODE_START, INSTITUTION_CODE_LENGTH});
            FIELD_POSITIONS.put(WalletField.WALLET_TYPE, new int[]{WALLET_TYPE_START, WALLET_TYPE_LENGTH});
            FIELD_POSITIONS.put(WalletField.ACCOUNTING_CODE, new int[]{ACCOUNTING_CODE_START, ACCOUNTING_CODE_LENGTH});
            FIELD_POSITIONS.put(WalletField.ACCOUNT_LEVEL, new int[]{ACCOUNT_LEVEL_START, ACCOUNT_LEVEL_LENGTH});
            FIELD_POSITIONS.put(WalletField.INTERNAL_WALLET_NUMBER, new int[]{INTERNAL_WALLET_NUMBER_START, INTERNAL_WALLET_NUMBER_LENGTH});
            FIELD_POSITIONS.put(WalletField.CHECK_DIGIT, new int[]{CHECK_DIGIT_START, CHECK_DIGIT_LENGTH});
        }
    
        public static String getWalletField(String walletId, WalletField field) {
            // Ensure the walletId is 19 characters long
            if (walletId.length() != 19) {
                return "Invalid wallet ID length";
            }
    
            // Get the start position and length for the requested field
            int[] position = FIELD_POSITIONS.get(field);
            if (position != null) {
                int start = position[0];
                int length = position[1];
                return walletId.substring(start, start + length);
            } else {
                return "Invalid field requested";
            }
        }







    
        public static void main(String[] args) {
            String walletId = "1234567890123456789";
            WalletField field = WalletField.INSTITUTION_CODE;
            System.out.println(getWalletField(walletId, field)); // Output: 234
        }
    }
    




    public static int luhnKey(String ccNum){

        int arr[]={0, 2, 4, 6, 8, 1, 3, 5, 7, 9};
          
          var len = ccNum.length();
          var  bit = true;
          var  sum = 0;
          var val=0;
    
          while (len>0) {
           
            val =Integer.parseInt(ccNum.substring(--len,len+1));
            sum += bit ? arr[val] : val;
            bit= !bit;
          }
          return (1000 - sum) % 10;
        
      };


      public static String generateMiseadispOTP(double amount, LocalDate date) {
        // Étape A: Année sur 2 positions
        String year = String.valueOf(date.getYear()).substring(2);
        
        // Étape B: Quantième de l’année sur 3 positions
        String dayOfYear = String.format("%03d", date.get(ChronoField.DAY_OF_YEAR));
        
        // Étape C: Prendre les 6 derniers chiffres du montant
        String amountPart = String.format("%06d", (int) (amount % 1_000_000));
        
        // Étape D: Générer un nombre aléatoire de 6 chiffres dont le dernier est non nul
        Random random = new Random();
        int randomNumber;
        do {
            randomNumber = 100000 + random.nextInt(900000);
        } while (randomNumber % 10 == 0);
        
        String randomPart = String.valueOf(randomNumber);
        
        // Étape E: Somme des deux valeurs sur 7 chiffres
        int sum = Integer.parseInt(amountPart) + Integer.parseInt(randomPart);
        String sumPart = String.format("%07d", sum % 10_000_000);
        
        // Étape F: Calcul de la clé LUHN
        int luhnKey = luhnKey(sumPart);
        
        // Construction du numéro OTP final
        return year + dayOfYear + sumPart + luhnKey;
    }



    //   public static void main(String[] args) {
      
    //     String valeurTest="105501100000005005";

    //     luhnKey(valeurTest);
    
    // }





}



