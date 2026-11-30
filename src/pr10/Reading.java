package pr10;

public class Reading {
    private final String st;
    private final double temp;
    private final int hum;

    public Reading(String st, double temp, int hum) {
        if (st == null || st.isBlank()) {
            throw new IllegalArgumentException("Название станции не может быть пустым");
        }
        this.st = st.trim();
        this.temp = temp;
        this.hum = hum;
    }

    // Разбор строки формата: st;temp;hum
    public static Reading parse(String line) {
        String[] parts = line.split(";");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Ожидалось 3 поля, получено: " + parts.length);
        }
        String st = parts[0].trim();
        double temp = Double.parseDouble(parts[1].trim());
        int hum = Integer.parseInt(parts[2].trim());
        return new Reading(st, temp, hum);
    }

    public String getSt() { return st; }
    public double getTemp() { return temp; }
    public int getHum() { return hum; }

    @Override
    public String toString() {
        return String.format("Станция: %-12s | Темп: %6.1f°C | Влажность: %d%%", st, temp, hum);
    }
}