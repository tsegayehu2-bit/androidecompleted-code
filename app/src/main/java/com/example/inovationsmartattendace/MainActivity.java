package com.example.inovationsmartattendace;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanIntentResult;
import com.journeyapps.barcodescanner.ScanOptions;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private UserDao userDao;
    private AttendanceDao attendanceDao;

    private LinearLayout layoutLogin, layoutRegister, layoutDashboard, layoutAuth;
    private View layoutSuccess;
    private EditText etLoginId, etLoginPhone, etRegName, etRegId, etRegPhone, etManualBarcode;
    private Spinner spinnerDept, spinnerGender, spinnerRole, spinnerCourseDash, spinnerYear;
    private TextView tvStatTotal, tvStatMy, tvWelcomeUser, tvUserDept;
    private AttendanceAdapter adapter;
    private Button btnSettings;

    private User currentUser;
    private FusedLocationProviderClient fusedLocationClient;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final String[] departments = {"Computer Science", "Software", "Information Technology", "Business", "Economics", "Chemistry", "Biology", "Plant Science", "Animal Science", "Geology", "Mathematics", "Physics"};
    private final String[] genders = {"Male", "Female"};
    private final String[] roles = {"student", "admin", "teacher", "staff"};
    private final String[] years = {"1st", "2nd", "3rd", "4th", "5th"};
    
    private final Map<String, String[]> deptCourses = new HashMap<>();

    private final ActivityResultLauncher<ScanOptions> barcodeLauncher = registerForActivityResult(new ScanContract(),
            (ScanIntentResult result) -> {
                if (result.getContents() != null) {
                    processAttendance(result.getContents());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initCourseData();
        AppDatabase db = AppDatabase.getDatabase(this);
        userDao = db.userDao();
        attendanceDao = db.attendanceDao();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        initViews();
        setupListeners();
        checkAndCreateDefaultUsers();
        requestPermissions();

        showLogin();
    }

    private void initCourseData() {
        deptCourses.put("Computer Science", new String[]{"CS101: Programming", "CS102: Data Structures", "CS103: Operating Systems", "CS104: Database Systems", "CS105: AI", "CS106: Computer Networks"});
        deptCourses.put("Software", new String[]{"SE201: Requirements", "SE202: Design", "SE203: Architecture", "SE204: Testing", "SE205: Agile", "SE206: Maintenance"});
        deptCourses.put("Information Technology", new String[]{"IT301: Web Dev", "IT302: Cybersecurity", "IT303: Cloud Computing", "IT304: IT Project Management", "IT305: Systems Admin", "IT306: Multimedia"});
        
        for (String dept : departments) {
            if (!deptCourses.containsKey(dept)) {
                deptCourses.put(dept, new String[]{dept + " Course 1", dept + " Course 2", dept + " Course 3", dept + " Course 4", dept + " Course 5", dept + " Course 6"});
            }
        }
    }

    private void initViews() {
        layoutAuth = findViewById(R.id.layoutAuth);
        layoutLogin = findViewById(R.id.layoutLogin);
        layoutRegister = findViewById(R.id.layoutRegister);
        layoutDashboard = findViewById(R.id.layoutDashboard);
        layoutSuccess = findViewById(R.id.layoutSuccess);

        etLoginId = findViewById(R.id.etLoginId);
        etLoginPhone = findViewById(R.id.etLoginPhone);
        etRegName = findViewById(R.id.etRegName);
        etRegId = findViewById(R.id.etRegId);
        etRegPhone = findViewById(R.id.etRegPhone);
        etManualBarcode = findViewById(R.id.etManualBarcode);

        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvUserDept = findViewById(R.id.tvUserDept);
        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatMy = findViewById(R.id.tvStatMy);

        spinnerYear = findViewById(R.id.spinnerYear);
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(yearAdapter);

        spinnerDept = findViewById(R.id.spinnerDept);
        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, departments);
        deptAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDept.setAdapter(deptAdapter);

        spinnerGender = findViewById(R.id.spinnerGender);
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genders);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);

        spinnerRole = findViewById(R.id.spinnerRole);
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(roleAdapter);

        spinnerCourseDash = findViewById(R.id.spinnerCourseDash);

        RecyclerView rvAttendance = findViewById(R.id.rvAttendance);
        rvAttendance.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttendanceAdapter(new ArrayList<>());
        rvAttendance.setAdapter(adapter);

        btnSettings = findViewById(R.id.btnSettings);
    }

    private void setupListeners() {
        findViewById(R.id.btnLogin).setOnClickListener(v -> handleLogin());
        findViewById(R.id.btnRegister).setOnClickListener(v -> handleRegister());
        findViewById(R.id.btnScan).setOnClickListener(v -> startBarcodeScanner());
        findViewById(R.id.btnSubmitManual).setOnClickListener(v -> {
            String barcode = etManualBarcode.getText().toString().trim();
            if (!barcode.isEmpty()) processAttendance(barcode);
            else Toast.makeText(this, "Enter barcode", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.tvGoToRegister).setOnClickListener(v -> showRegister());
        findViewById(R.id.tvGoToLogin).setOnClickListener(v -> showLogin());
        findViewById(R.id.btnLogout).setOnClickListener(v -> logout());

        btnSettings.setOnClickListener(v -> Toast.makeText(this, "Settings coming soon", Toast.LENGTH_SHORT).show());
    }

    private void handleLogin() {
        String id = etLoginId.getText().toString().trim();
        String phone = etLoginPhone.getText().toString().trim();

        if (id.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please enter ID and Phone", Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            User user = userDao.getUserByUniversityId(id);
            runOnUiThread(() -> {
                if (user != null && user.phone.equals(phone)) {
                    if ("active".equals(user.status)) {
                        currentUser = user;
                        showDashboard();
                        
                        String loginMsg = "✅ LOGIN SUCCESSFUL!\n" +
                                         "Name: " + user.name + "\n" +
                                         "ID: " + user.universityId + "\n" +
                                         "Dept: " + user.department + "\n" +
                                         "Phone: " + user.phone + "\n" +
                                         "Role: " + user.role + "\n" +
                                         "Year: " + user.year + "\n" +
                                         "Barcode: " + user.barcode;
                        sendSMS(user.phone, loginMsg);
                        
                        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Account is inactive.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Invalid credentials!", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void handleRegister() {
        String name = etRegName.getText().toString().trim();
        String id = etRegId.getText().toString().trim();
        String phone = etRegPhone.getText().toString().trim();
        String year = spinnerYear.getSelectedItem().toString();
        String dept = spinnerDept.getSelectedItem().toString();
        String gender = spinnerGender.getSelectedItem().toString();
        String role = spinnerRole.getSelectedItem().toString();

        if (name.isEmpty() || id.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            if (userDao.getUserByUniversityId(id) != null) {
                runOnUiThread(() -> Toast.makeText(this, "ID already exists!", Toast.LENGTH_SHORT).show());
                return;
            }

            String barcode = "BAR_" + dept.toUpperCase().replace(" ", "_");
            User newUser = new User(name, id, "", phone, dept, gender, role, year, barcode, "active");
            userDao.insert(newUser);

            runOnUiThread(() -> {
                Toast.makeText(this, "Registered successfully!", Toast.LENGTH_SHORT).show();
                showLogin();
            });
        });
    }

    private void startBarcodeScanner() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Scan Barcode for " + spinnerCourseDash.getSelectedItem().toString());
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        options.setCaptureActivity(CaptureActivityPortrait.class);
        options.setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES);
        barcodeLauncher.launch(options);
    }

    private void processAttendance(String scannedBarcode) {
        if (currentUser == null) return;

        if (currentUser.barcode.equals(scannedBarcode) || "admin".equals(currentUser.role)) {
            String courseSelection = spinnerCourseDash.getSelectedItem().toString();
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            executor.execute(() -> {
                Attendance existing = attendanceDao.getAttendanceForUserToday(currentUser.id, today);
                runOnUiThread(() -> {
                    if (existing != null) {
                        Toast.makeText(this, "Already marked today!", Toast.LENGTH_SHORT).show();
                    } else {
                        markAttendance(currentUser, scannedBarcode, courseSelection);
                    }
                });
            });
        } else {
            Toast.makeText(this, "Invalid Barcode for your Department!", Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressLint("MissingPermission")
    private void markAttendance(User user, String barcode, String courseSelection) {
        String courseName = courseSelection;
        String courseCode = "";
        if (courseSelection.contains(":")) {
            String[] parts = courseSelection.split(":");
            courseCode = parts[0].trim();
            courseName = parts[1].trim();
        }

        final String finalCourseName = courseName;
        final String finalCourseCode = courseCode;

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            saveAttendance(user, barcode, "Location Denied", 0.0, 0.0, finalCourseName, finalCourseCode);
            return;
        }

        CancellationTokenSource cts = new CancellationTokenSource();
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken())
                .addOnSuccessListener(this, (Location location) -> {
                    if (location != null) {
                        executor.execute(() -> {
                            String locStr = getAddressFromLocation(location.getLatitude(), location.getLongitude());
                            runOnUiThread(() -> saveAttendance(user, barcode, locStr, location.getLatitude(), location.getLongitude(), finalCourseName, finalCourseCode));
                        });
                    } else {
                        fusedLocationClient.getLastLocation().addOnSuccessListener(this, (Location lastLoc) -> {
                            if (lastLoc != null) {
                                executor.execute(() -> {
                                    String locStr = getAddressFromLocation(lastLoc.getLatitude(), lastLoc.getLongitude());
                                    runOnUiThread(() -> saveAttendance(user, barcode, locStr, lastLoc.getLatitude(), lastLoc.getLongitude(), finalCourseName, finalCourseCode));
                                });
                            } else {
                                saveAttendance(user, barcode, "University Main Campus", 0.0, 0.0, finalCourseName, finalCourseCode);
                            }
                        });
                    }
                });
    }

    private String getAddressFromLocation(double lat, double lng) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i <= address.getMaxAddressLineIndex(); i++) {
                    sb.append(address.getAddressLine(i)).append(", ");
                }
                return sb.toString();
            }
        } catch (Exception ignored) {}
        return String.format(Locale.getDefault(), "Lat: %.7f, Lng: %.7f", lat, lng);
    }

    private void saveAttendance(User user, String barcode, String location, double lat, double lng, String courseName, String courseCode) {
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        String day = new SimpleDateFormat("EEEE", Locale.getDefault()).format(new Date());
        String month = new SimpleDateFormat("MMMM", Locale.getDefault()).format(new Date());
        String yearStr = new SimpleDateFormat("yyyy", Locale.getDefault()).format(new Date());

        String latStr = String.format(Locale.getDefault(), "%.7f", lat);
        String lngStr = String.format(Locale.getDefault(), "%.7f", lng);

        executor.execute(() -> {
            Attendance att = new Attendance(user.id, barcode, "present", "Android Device", location, latStr, lngStr, courseName, courseCode, user.year, date, time);
            attendanceDao.insert(att);
            runOnUiThread(() -> {
                if (layoutSuccess != null) {
                    layoutSuccess.setVisibility(View.VISIBLE);
                    new Handler(Looper.getMainLooper()).postDelayed(() -> layoutSuccess.setVisibility(View.GONE), 3000);
                }

                StringBuilder msg = new StringBuilder();
                msg.append("✅ ATTENDANCE MARKED!\n");
                msg.append("Full Name: ").append(user.name).append("\n");
                msg.append("ID: ").append(user.universityId).append("\n");
                msg.append("Department: ").append(user.department).append("\n");
                msg.append("Phone Number: ").append(user.phone).append("\n");
                msg.append("Role: ").append(user.role).append("\n");
                msg.append("Year: ").append(user.year).append("\n");

                if ("student".equalsIgnoreCase(user.role)) {
                    msg.append("Course Name: ").append(courseName).append("\n");
                    msg.append("Course Code: ").append(courseCode).append("\n");
                    msg.append("Lecturer: Assigned\n");
                } else {
                    msg.append("Task: Duty Assigned\n");
                }

                msg.append("Day: ").append(day).append("\n");
                msg.append("Month: ").append(month).append("\n");
                msg.append("Year: ").append(yearStr).append("\n");
                msg.append("Time: ").append(time).append("\n");
                msg.append("Location: ").append(location).append("\n");
                msg.append("Longitude: ").append(lngStr).append("\n");
                msg.append("Latitude: ").append(latStr).append("\n");
                msg.append("Specific Location Name: ").append(location);

                sendSMS(user.phone, msg.toString());
                Toast.makeText(this, "Attendance Marked!", Toast.LENGTH_SHORT).show();
                refreshStats();
            });
        });
    }

    private void refreshStats() {
        if (currentUser == null) return;
        executor.execute(() -> {
            List<AttendanceWithUser> list;
            if ("admin".equals(currentUser.role)) {
                list = attendanceDao.getAllAttendance();
            } else {
                list = attendanceDao.getAttendanceForUser(currentUser.id);
            }
            int myCount = attendanceDao.getAttendanceForUser(currentUser.id).size();
            int totalCount = attendanceDao.getAllAttendance().size();
            
            runOnUiThread(() -> {
                if ("admin".equals(currentUser.role)) {
                    findViewById(R.id.layoutStatTotal).setVisibility(View.VISIBLE);
                } else {
                    findViewById(R.id.layoutStatTotal).setVisibility(View.GONE);
                }
                tvStatMy.setText(String.valueOf(myCount));
                tvStatTotal.setText(String.valueOf(totalCount));
                adapter.updateList(list);
            });
        });
    }

    private void sendSMS(String phone, String message) {
        try {
            SmsManager smsManager;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                smsManager = this.getSystemService(SmsManager.class);
            } else {
                smsManager = SmsManager.getDefault();
            }
            if (smsManager != null && ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                ArrayList<String> parts = smsManager.divideMessage(message);
                smsManager.sendMultipartTextMessage(phone, null, parts, null, null);
            }
        } catch (Exception ignored) {}
    }

    private void checkAndCreateDefaultUsers() {
        executor.execute(() -> {
            if (userDao.getUserCount() == 0) {
                userDao.insert(new User("Admin User", "ADM001", "admin@univ.edu", "0911111111", "Administration", "Male", "admin", "1st", "BAR_ADMIN", "active"));
            }
        });
    }

    private void showLogin() {
        layoutAuth.setVisibility(View.VISIBLE);
        layoutLogin.setVisibility(View.VISIBLE);
        layoutRegister.setVisibility(View.GONE);
        layoutDashboard.setVisibility(View.GONE);
        currentUser = null;
    }

    private void showRegister() {
        layoutAuth.setVisibility(View.VISIBLE);
        layoutLogin.setVisibility(View.GONE);
        layoutRegister.setVisibility(View.VISIBLE);
        layoutDashboard.setVisibility(View.GONE);
    }

    private void showDashboard() {
        layoutAuth.setVisibility(View.GONE);
        layoutDashboard.setVisibility(View.VISIBLE);
        String welcome = String.format(Locale.getDefault(), "Welcome, %s (%s)", currentUser.name, currentUser.role);
        tvWelcomeUser.setText(welcome);
        String deptInfo = String.format(Locale.getDefault(), "%s | %s | %s Year", currentUser.department, currentUser.gender, currentUser.year);
        tvUserDept.setText(deptInfo);
        
        String[] courses = deptCourses.get(currentUser.department);
        if (courses != null) {
            ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, courses);
            courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCourseDash.setAdapter(courseAdapter);
        }
        
        refreshStats();
    }

    private void logout() {
        showLogin();
    }

    private void requestPermissions() {
        String[] permissions = {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.SEND_SMS,
                Manifest.permission.CAMERA
        };
        List<String> listPermissionsNeeded = new ArrayList<>();
        for (String p : permissions) {
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                listPermissionsNeeded.add(p);
            }
        }
        if (!listPermissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this, listPermissionsNeeded.toArray(new String[0]), 100);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
