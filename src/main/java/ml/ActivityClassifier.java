package ml;

import weka.core.*;
import weka.core.converters.ConverterUtils.DataSource;
import weka.classifiers.lazy.IBk;
import weka.classifiers.meta.FilteredClassifier;
import weka.filters.unsupervised.attribute.Standardize;

public class ActivityClassifier {
    private Instances dataset;
    private FilteredClassifier classifier;

    public ActivityClassifier(String arffPath) throws Exception {
        DataSource source = new DataSource(arffPath);
        dataset = source.getDataSet();
        if (dataset.classIndex() == -1) {
            dataset.setClassIndex(0); // ActivityType is first attribute
        }
        // Use k-NN with standardization to improve separation on numeric features
        IBk knn = new IBk(3);
        Standardize std = new Standardize();
        std.setInputFormat(dataset);
        classifier = new FilteredClassifier();
        classifier.setFilter(std);
        classifier.setClassifier(knn);
        classifier.buildClassifier(dataset);
    }

    public String predict(double duration, double distance, double calories) throws Exception {
        double[] vals = new double[dataset.numAttributes()];
        // class attribute is index 0, set as missing
        for (int i = 0; i < vals.length; i++) vals[i] = Utils.missingValue();
        // set numeric attributes by index: Duration index 1, Distance index 2, Calories index 3
        vals[1] = duration;
        vals[2] = distance;
        vals[3] = calories;
        Instance inst = new DenseInstance(1.0, vals);
        inst.setDataset(dataset);
        double idx = classifier.classifyInstance(inst);
        return dataset.classAttribute().value((int) idx);
    }
}
