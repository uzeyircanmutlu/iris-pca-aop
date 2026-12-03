package com.iris.pca.aspect;

import com.iris.pca.annotation.ValidateData;
import com.iris.pca.exception.InvalidDataException;
import com.iris.pca.model.IrisSample;
import com.iris.pca.model.PcaResult;
import org.apache.commons.math3.linear.RealMatrix;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Aspect
@Component
@Order(4)
public class ValidationAspect {
    private static final Logger log = LoggerFactory.getLogger(ValidationAspect.class);

    @Before("@annotation(validateData)")
    public void validateMethodInputs(JoinPoint joinPoint, ValidateData validateData) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.info("[AOP-VALIDATE] '{}' icin dogrulama baslatildi ({})", methodName, validateData.description());

        for (Object arg : args) {
            if (arg == null) {
                throw new InvalidDataException(methodName + " metoduna null parametre gonderilemez.");
            }

            if (arg instanceof String str) {
                if (str.isBlank()) {
                    throw new InvalidDataException(methodName + " metodu icin bos metin/yol gonderilemez.");
                }
                if ("loadDataset".equals(methodName) && !Files.exists(Path.of(str))) {
                    throw new InvalidDataException("Iris veri seti dosyasi bulunamadi: " + str);
                }
            }

            if (arg instanceof List<?> list) {
                if (list.isEmpty()) {
                    throw new InvalidDataException(methodName + " metodu icin veri listesi bos olamaz.");
                }
                for (Object item : list) {
                    if (item instanceof IrisSample sample) {
                        for (double val : sample.toFeatureArray()) {
                            if (Double.isNaN(val) || Double.isInfinite(val)) {
                                throw new InvalidDataException("Veri setinde gecersiz sayisal deger (NaN/Infinite) tespit edildi: " + sample);
                            }
                        }
                        if (sample.getSpecies() == null || sample.getSpecies().isBlank()) {
                            throw new InvalidDataException("Sinif etiketi (species) bos olamaz.");
                        }
                    }
                }
            }

            if (arg instanceof RealMatrix matrix) {
                if (matrix.getRowDimension() == 0 || matrix.getColumnDimension() == 0) {
                    throw new InvalidDataException("Matris boyutlari 0 olamaz.");
                }
                for (int r = 0; r < matrix.getRowDimension(); r++) {
                    for (int c = 0; c < matrix.getColumnDimension(); c++) {
                        double val = matrix.getEntry(r, c);
                        if (Double.isNaN(val) || Double.isInfinite(val)) {
                            throw new InvalidDataException(
                                    String.format("Matriste gecersiz deger tespit edildi [%d, %d]: %f", r, c, val));
                        }
                    }
                }
            }

            if (arg instanceof Integer numComponents && "projectData".equals(methodName)) {
                if (numComponents < 1 || numComponents > 4) {
                    throw new InvalidDataException(
                            "PCA bilesen sayisi 1 ile 4 arasinda olmalidir. Girilen deger: " + numComponents);
                }
            }

            if (arg instanceof PcaResult pcaResult) {
                if (pcaResult.getProjectedData() == null || pcaResult.getProjectedData().length == 0) {
                    throw new InvalidDataException("Gorsellestirme icin PCA projeksiyon verisi bos olamaz.");
                }
            }
        }

        log.info("[AOP-VALIDATE] '{}' dogrulamadan basariyla gecti.", methodName);
    }
}
