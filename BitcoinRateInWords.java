// Question 2: Fetch Bitcoin price in INR from CoinGecko API and print it in words
// Uses Indian number system: Crore, Lakh, Thousand, Hundred
// Uses Java's built-in HttpClient (no extra libraries needed)

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class BitcoinRateInWords {

    // Words for numbers 1 to 19 (direct lookup)
    private static final String[] ONES = {
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven",
            "Eight", "Nine", "Ten", "Eleven", "Twelve", "Thirteen",
            "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
    };

    // Words for multiples of 10: 20, 30, 40 ... 90
    private static final String[] TENS = {
            "", "", "Twenty", "Thirty", "Forty", "Fifty",
            "Sixty", "Seventy", "Eighty", "Ninety"
    };

    // Converts a number between 1 and 99 into words
    // Example: 45 -> "Forty Five"
    private static String twoDigitWords(int n) {
        if (n == 0) return "";
        if (n < 20) return ONES[n];                    // 1-19: direct lookup
        // 20-99: combine tens word + ones word
        return TENS[n / 10] + (n % 10 != 0 ? " " + ONES[n % 10] : "");
    }

    // Converts a number between 1 and 999 into words
    // Example: 523 -> "Five Hundred and Twenty Three"
    private static String threeDigitWords(int n) {
        if (n == 0) return "";
        if (n < 100) return twoDigitWords(n);           // no hundreds part
        String result = ONES[n / 100] + " Hundred";
        int remainder = n % 100;
        if (remainder != 0) {
            result += " and " + twoDigitWords(remainder);
        }
        return result;
    }

    // Converts any large number to words using Indian system
    // Indian groups: Crore (10^7), Lakh (10^5), Thousand (10^3), Hundred (10^2)
    // Example: 7823123 -> "Seventy Eight Lakh Twenty Three Thousand One Hundred and Twenty Three"
    public static String toIndianWords(long amount) {
        if (amount == 0) return "Zero";

        StringBuilder words = new StringBuilder();

        // Handle Crores (every 10 million)
        long crores = amount / 10_000_000L;
        if (crores > 0) {
            words.append(threeDigitWords((int) crores)).append(" Crore ");
            amount %= 10_000_000L;  // remove crores part
        }

        // Handle Lakhs (every 100,000)
        long lakhs = amount / 100_000L;
        if (lakhs > 0) {
            words.append(twoDigitWords((int) lakhs)).append(" Lakh ");
            amount %= 100_000L;     // remove lakhs part
        }

        // Handle Thousands
        long thousands = amount / 1_000L;
        if (thousands > 0) {
            words.append(twoDigitWords((int) thousands)).append(" Thousand ");
            amount %= 1_000L;       // remove thousands part
        }

        // Handle remaining hundreds and below
        if (amount > 0) {
            words.append(threeDigitWords((int) amount));
        }

        return words.toString().trim();
    }

    // Makes an HTTP GET request and returns the response as text
    private static String httpGet(String url) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    // Finds a number value in a JSON string by its key name
    // Example: for key "inr" in {"bitcoin":{"inr":7823123}} it returns 7823123
    private static long extractJsonNumber(String json, String key) {
        String searchToken = "\"" + key + "\":";
        int keyIndex = json.indexOf(searchToken);
        if (keyIndex == -1) throw new IllegalArgumentException("Key not found: " + key);

        int start = keyIndex + searchToken.length();
        int end   = start;

        // Move forward as long as we see digits or decimal point
        while (end < json.length() &&
                (Character.isDigit(json.charAt(end)) || json.charAt(end) == '.')) {
            end++;
        }

        // Remove decimal part if present (we only need the integer)
        String numberStr = json.substring(start, end);
        if (numberStr.contains(".")) {
            numberStr = numberStr.substring(0, numberStr.indexOf('.'));
        }
        return Long.parseLong(numberStr);
    }

    public static void main(String[] args) {
        // CoinGecko public API URL - gives Bitcoin price in USD, INR and EUR
        String apiUrl = "https://api.coingecko.com/api/v3/simple/price"
                + "?ids=bitcoin&vs_currencies=usd,inr,eur";

        try {
            System.out.println("Fetching Bitcoin price from CoinGecko API...");
            String jsonResponse = httpGet(apiUrl);
            System.out.println("API Response: " + jsonResponse);

            // Pull the INR value out of the JSON
            long inrPrice = extractJsonNumber(jsonResponse, "inr");
            System.out.println("Bitcoin price in INR (number): " + inrPrice);

            // Convert the number to Indian-system words
            System.out.println("Bitcoin price in INR (words)  : " + toIndianWords(inrPrice));

        } catch (Exception e) {
            // If API fails, show the words converter still works with a sample value
            System.out.println("Note: Live API unavailable. Showing example from assignment.");
            long example = 7823123L;
            System.out.println("Example INR value : " + example);
            System.out.println("In words          : " + toIndianWords(example));
        }
    }
}

/* Output

Fetching Bitcoin price from CoinGecko API...
API Response: {"bitcoin":{"usd":74524,"inr":6935259,"eur":63131}}
Bitcoin price in INR (number): 6935259
Bitcoin price in INR (words)  : Sixty Nine Lakh Thirty Five Thousand Two Hundred and Fifty Nine

Process finished with exit code 0

 */