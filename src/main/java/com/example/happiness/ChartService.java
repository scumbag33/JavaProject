package com.example.happiness;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.File;
import java.io.IOException;
import java.util.Map;

public class ChartService {

    public void saveBarChart(
            String title,
            String categoryAxisLabel,
            String valueAxisLabel,
            Map<String, Double> data,
            String outputPath
    ) throws IOException {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            dataset.addValue(entry.getValue(), valueAxisLabel, entry.getKey());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                title,
                categoryAxisLabel,
                valueAxisLabel,
                dataset,
                PlotOrientation.HORIZONTAL,
                false,
                true,
                false
        );

        File outFile = new File(outputPath);
        if (outFile.getParentFile() != null) {
            outFile.getParentFile().mkdirs();
        }
        ChartUtils.saveChartAsPNG(outFile, chart, 1000, 600);
    }
}
