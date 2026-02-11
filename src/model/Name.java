package model;

public class Name {
    private String first;
    private String middle; // optional
    private String last;

    public Name(String first, String middle, String last) {
        this.first = first;
        this.middle = (middle == null || middle.isBlank()) ? null : middle;
        this.last = last;
    }

    public String getFirst() { return first; }
    public String getMiddle() { return middle; }
    public String getLast() { return last; }

    public void setFirst(String first) { this.first = first; }
    public void setMiddle(String middle) { this.middle = middle; }
    public void setLast(String last) { this.last = last; }

    public String getInitials() {
        StringBuilder sb = new StringBuilder();
        if (first != null && !first.isBlank()) sb.append(Character.toUpperCase(first.charAt(0)));
        if (middle != null && !middle.isBlank()) sb.append(Character.toUpperCase(middle.charAt(0)));
        if (last != null && !last.isBlank()) sb.append(Character.toUpperCase(last.charAt(0)));
        return sb.toString();
    }

    @Override
    public String toString() {
        return middle == null ? (first + " " + last) : (first + " " + middle + " " + last);
    }
}

