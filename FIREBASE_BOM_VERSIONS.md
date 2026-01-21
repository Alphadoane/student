# Firebase BOM Version Troubleshooting

If you're getting dependency resolution errors, try these known stable Firebase BOM versions:

## Recommended Versions (in order of preference)

1. **33.0.0** - Current stable version
2. **32.7.0** - Previous stable version (was working in original code)
3. **32.0.0** - Older stable version

## How to Change the Version

In `app/build.gradle.kts`, update this line:

```kotlin
implementation(platform("com.google.firebase:firebase-bom:33.0.0"))
```

Change `33.0.0` to one of the versions above.

## Additional Troubleshooting Steps

1. **Check Internet Connection**: Firebase dependencies are downloaded from Google's Maven repository

2. **Clear Gradle Cache**:
   ```bash
   ./gradlew clean
   ./gradlew --refresh-dependencies
   ```

3. **Verify Repository Configuration**: 
   - Check `settings.gradle.kts` has `google()` repository
   - Should be in `dependencyResolutionManagement.repositories`

4. **Check Firebase Console**: 
   - Ensure your Firebase project is active
   - Verify `google-services.json` is correct

5. **Try Offline Mode**: 
   - In Android Studio: File → Settings → Build → Gradle
   - Uncheck "Offline work" if enabled

## Finding Latest Version

Check the latest Firebase BOM version at:
- https://firebase.google.com/docs/android/setup
- Or search "firebase bom latest version" in your browser

