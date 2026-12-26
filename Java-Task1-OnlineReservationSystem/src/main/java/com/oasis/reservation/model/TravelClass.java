
package com.oasis.reservation.model;

public enum TravelClass {

    SLEEPER("SL", "Sleeper"),
    AC_THREE_TIER("3A", "AC 3 Tier"),
    AC_TWO_TIER("2A", "AC 2 Tier"),
    AC_FIRST_CLASS("1A", "AC First Class"),
    AC_CHAIR_CAR("CC", "AC Chair Car"),
    SECOND_SITTING("2S", "Second Sitting");

    private final String code;
    private final String displayName;

    TravelClass(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static TravelClass fromCode(String code) {
        for (TravelClass travelClass : values()) {
            if (travelClass.code.equalsIgnoreCase(code)) {
                return travelClass;
            }
        }

        throw new IllegalArgumentException(
                "Invalid travel class: " + code
        );
    }

    @Override
    public String toString() {
        return displayName;
    }
}
