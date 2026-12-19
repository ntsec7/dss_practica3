package es.ugr.dss.dssshop;

public class AdminSession {

    private static String authorization;

    public static void login(String token){
        authorization=token;
    }

    public static String getAuthorization() {
        return authorization;
    }

    public static boolean isLoggedIn() {
        return authorization != null;
    }

    public static void logout() {
        authorization = null;
    }

}
