package servlets;
import weka.classifiers.Evaluation;
import weka.classifiers.lazy.IBk;
import weka.classifiers.meta.FilteredClassifier;
import weka.core.Debug;
import weka.core.Instances;
import weka.core.converters.ConverterUtils;
import weka.filters.unsupervised.attribute.Standardize;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class MLEvaluateServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String arff = getServletContext().getRealPath("/WEB-INF/dataset.arff");
            ConverterUtils.DataSource src = new ConverterUtils.DataSource(arff);
            Instances data = src.getDataSet();
            if (data.classIndex() == -1) data.setClassIndex(0);

            // Build same pipeline as production: Standardize + IBk(3)
            IBk knn = new IBk(3);
            FilteredClassifier fc = new FilteredClassifier();
            fc.setFilter(new Standardize());
            fc.setClassifier(knn);

            // Stratified split 70/30
            Instances rand = new Instances(data);
            rand.randomize(new Debug.Random(42));
            if (rand.classAttribute().isNominal()) rand.stratify(10);
            int trainSize = (int) Math.round(rand.numInstances() * 0.7);
            int testSize = rand.numInstances() - trainSize;
            Instances train = new Instances(rand, 0, trainSize);
            Instances test = new Instances(rand, trainSize, testSize);

            fc.buildClassifier(train);
            Evaluation eval = new Evaluation(train);
            eval.evaluateModel(fc, test);

            req.setAttribute("accuracy", String.format("%.2f", (1.0 - eval.errorRate()) * 100));
            req.setAttribute("summary", eval.toSummaryString());
            req.setAttribute("matrix", eval.toMatrixString());
            req.setAttribute("classDetails", eval.toClassDetailsString());
        } catch (Exception e) {
            req.setAttribute("error", "Evaluation failed: " + e.getMessage());
        }
        req.getRequestDispatcher("/ml.jsp").forward(req, resp);
    }
}
