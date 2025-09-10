package ai.podcastle.configuration;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class PathConstants {

    public static final Path DATA_OUTPUT_DIRECTORY = Paths.get("target/dataOutput");
    public static final Path EXPORT_ZIP_PATH = DATA_OUTPUT_DIRECTORY.resolve("amplitudeExport.zip");
    public static final Path UNZIPPED_DIRECTORY = DATA_OUTPUT_DIRECTORY.resolve("unzipped");
    public static final Path USERS_DIRECTORY = DATA_OUTPUT_DIRECTORY.resolve("users");
    public static final Path SUBSCRIPTION_CANCEL_USERS_DIRECTORY = USERS_DIRECTORY.resolve("subscriptionCancelUserEvents");
    public static final Path SUBSCRIPTION_CANCEL_USERS_FILE = SUBSCRIPTION_CANCEL_USERS_DIRECTORY.resolve("subscription_cancel_users.json");
    public static final Path TRIAL_CANCEL_USERS_DIRECTORY = USERS_DIRECTORY.resolve("trialCancelUserEvents");
    public static final Path TRIAL_CANCEL_USERS_FILE = TRIAL_CANCEL_USERS_DIRECTORY.resolve("trial_cancel_users.json");
}
