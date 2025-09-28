package com.example.dpscalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;

public class DPSCalculatorActivity extends AppCompatActivity {

    private EditText etMinBaseDamage;
    private EditText etMaxBaseDamage;
    private EditText etAttackSpeed;
    private EditText etElementalChance;
    private EditText etMinElementalDamage;
    private EditText etMaxElementalDamage;
    private EditText etCriticalChance;
    private EditText etCriticalMultiplier;
    private EditText etMagazineSize;
    private EditText etReloadTime;
    private Button btnCalculateDPS;
    private TextView tvDpsResult;
    private TextView tvDetailedResults;

    private DecimalFormat df = new DecimalFormat("0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar vistas
        initViews();

        // Configurar listener del botón
        btnCalculateDPS.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateDPS();
            }
        });
    }
    private void initViews() {
        etMinBaseDamage = findViewById(R.id.etMinBaseDamage);
        etMaxBaseDamage = findViewById(R.id.etMaxBaseDamage);
        etAttackSpeed = findViewById(R.id.etAttackSpeed);
        etElementalChance = findViewById(R.id.etElementalChance);
        etMinElementalDamage = findViewById(R.id.etMinElementalDamage);
        etMaxElementalDamage = findViewById(R.id.etMaxElementalDamage);
        etCriticalChance = findViewById(R.id.etCriticalChance);
        etCriticalMultiplier = findViewById(R.id.etCriticalMultiplier);
        etMagazineSize = findViewById(R.id.etMagazineSize);
        etReloadTime = findViewById(R.id.etReloadTime);
        btnCalculateDPS = findViewById(R.id.btnCalculateDPS);
        tvDpsResult = findViewById(R.id.tvDpsResult);
        tvDetailedResults = findViewById(R.id.tvDetailedResults);
    }

    private void calculateDPS() {
        try {
            // Obtener valores de los campos de entrada
            double minBaseDamage = getDoubleValue(etMinBaseDamage);
            double maxBaseDamage = getDoubleValue(etMaxBaseDamage);
            double attackSpeed = getDoubleValue(etAttackSpeed);
            double elementalChance = getDoubleValue(etElementalChance);
            double minElementalDamage = getDoubleValue(etMinElementalDamage);
            double maxElementalDamage = getDoubleValue(etMaxElementalDamage);
            double criticalChance = getDoubleValue(etCriticalChance);
            double criticalMultiplier = getDoubleValue(etCriticalMultiplier);
            double magazineSize = getDoubleValue(etMagazineSize);
            double reloadTime = getDoubleValue(etReloadTime);

            // Validaciones básicas
            if (minBaseDamage == 0 && maxBaseDamage == 0) {
                showToast("Ingresa al menos un valor de daño base");
                return;
            }

            if (attackSpeed <= 0) {
                showToast("La velocidad de ataque debe ser mayor a 0");
                return;
            }

            // 1. Calcular daño base promedio
            double avgBaseDamage = calculateAverageDamage(minBaseDamage, maxBaseDamage);

            // 2. Calcular daño elemental promedio (si aplica)
            double avgElementalDamage = 0;
            if (elementalChance > 0 && (minElementalDamage > 0 || maxElementalDamage > 0)) {
                double elementalDmg = calculateAverageDamage(minElementalDamage, maxElementalDamage);
                avgElementalDamage = elementalDmg * (elementalChance / 100.0);
            }

            // 3. Daño total base por hit (sin críticos)
            double baseDamagePerHit = avgBaseDamage + avgElementalDamage;

            // 4. Calcular DPS considerando críticos
            double dpsWithCrits = baseDamagePerHit;
            if (criticalChance > 0 && criticalMultiplier > 0) {
                double critChanceDecimal = criticalChance / 100.0;
                // DPS = BaseDamage * (1 - CritChance) + BaseDamage * CritMultiplier * CritChance
                dpsWithCrits = baseDamagePerHit * (1 - critChanceDecimal) +
                        (baseDamagePerHit * criticalMultiplier * critChanceDecimal);
            }

            // 5. Calcular velocidad de ataque efectiva (considerando magazine y recarga)
            double effectiveAttackRate = attackSpeed;
            if (magazineSize > 0 && reloadTime > 0) {
                // Tiempo para vaciar el magazine + tiempo de recarga
                double shotsPerSecond = attackSpeed;
                double timeToEmptyMag = magazineSize / shotsPerSecond;
                double totalCycleTime = timeToEmptyMag + reloadTime;
                effectiveAttackRate = magazineSize / totalCycleTime;
            }

            // 6. Calcular DPS final
            double finalDPS = dpsWithCrits * effectiveAttackRate;

            // Mostrar resultado principal
            tvDpsResult.setText("DPS: " + df.format(finalDPS));

            // Mostrar detalles del cálculo
            showCalculationDetails(avgBaseDamage, avgElementalDamage, dpsWithCrits,
                    effectiveAttackRate, finalDPS, criticalChance,
                    criticalMultiplier, magazineSize, reloadTime);

        } catch (Exception e) {
            showToast("Error en el cálculo: " + e.getMessage());
        }
    }

    private double calculateAverageDamage(double minDamage, double maxDamage) {
        if (minDamage == 0 && maxDamage == 0) return 0;
        if (minDamage == 0) return maxDamage;
        if (maxDamage == 0) return minDamage;
        return (minDamage + maxDamage) / 2.0;
    }

    private void showCalculationDetails(double avgBaseDamage, double avgElementalDamage,
                                        double damagePerHit, double effectiveAttackRate,
                                        double finalDPS, double criticalChance,
                                        double criticalMultiplier, double magazineSize,
                                        double reloadTime) {
        StringBuilder details = new StringBuilder();

        details.append("═══ CALCULATION BREAKDOWN ═══\n\n");

        details.append("• Base damage per hit: ").append(df.format(avgBaseDamage)).append("\n");

        if (avgElementalDamage > 0) {
            details.append("• Elemental damage per hit: ").append(df.format(avgElementalDamage)).append("\n");
        }

        details.append("• Total damage per hit: ").append(df.format(damagePerHit)).append("\n");

        if (criticalChance > 0) {
            details.append("• Critical chance: ").append(df.format(criticalChance)).append("%\n");
            details.append("• Critical multiplier: ").append(df.format(criticalMultiplier)).append("x\n");
        }

        details.append("• Attack rate: ").append(df.format(effectiveAttackRate)).append(" hits/sec\n");

        if (magazineSize > 0 && reloadTime > 0) {
            details.append("• Magazine size: ").append((int)magazineSize).append(" shots\n");
            details.append("• Reload time: ").append(df.format(reloadTime)).append(" sec\n");
            details.append("• (Reload time considered in calculation)\n");
        }

        details.append("\n• FINAL DPS: ").append(df.format(finalDPS));

        tvDetailedResults.setText(details.toString());
        tvDetailedResults.setVisibility(View.VISIBLE);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private double getDoubleValue(EditText editText) {
        String text = editText.getText().toString().trim();
        if (text.isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}