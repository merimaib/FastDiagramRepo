import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.constraints.Constraint;
import org.chocosolver.solver.variables.IntVar;


import lombok.NonNull;
import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.constraints.Constraint;
import org.chocosolver.solver.variables.IntVar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkElementIndex;


import java.util.List;

public class Main {


    public static IntVar[] vars;

    public static int counter;

    public static List<ConstraintWrapper> kb;

    public static List<ConstraintWrapper> cr;
    public static String[] varNames = new String[] {"type", "pdc", "fuel", "skibag", "4-wheel"};

    private static void createVariables(Model model) {  // code provided by prof
        // 1 - city , 2 - limo , 3 - combi, 4 - xdrive
        IntVar type = model.intVar(varNames[0], new int[]{1, 2, 3, 4});
        // 0 - nno , 1 - yes
        IntVar pdc = model.intVar(varNames[1], new int[]{0, 1});
        // 1 - 4l, 2 - 6l, 3 - 10l
        IntVar fuel = model.intVar(varNames[2], new int[]{1, 2, 3});
        // Other variables
        // 0 - no, 1 - yes
        IntVar skibag = model.intVar(varNames[3], new int[]{0, 1});
        // 0 - no, 1 - yes
        IntVar wheel_4 = model.intVar(varNames[4], new int[]{0, 1});

        vars = new IntVar[] {type, pdc, fuel, skibag, wheel_4};
    }

    public static List<Constraint> getConstraints(@NonNull Model model, int startIdx, int endIdx) {
        Constraint[] cstrs = model.getCstrs();

        checkElementIndex(startIdx, cstrs.length, "startIdx must be within the range of constraints");
        checkElementIndex(endIdx, cstrs.length, "endIdx must be within the range of constraints");
        checkArgument(startIdx <= endIdx, "startIdx must be <= endIdx");

        List<Constraint> constraints = new LinkedList<>();
        int index = startIdx;
        while (index <= endIdx) {
            constraints.add(cstrs[index]);

            index++;
        }
        return constraints;
    }


    private static void createKB_Approach1(Model model) {


        //c1
        model.ifThen(
                model.arithm(vars[4],"=",1),
                model.arithm(vars[0],"=",4)
        );
        List<Constraint> cstrs = getConstraints(model, counter, model.getNbCstrs() - 1);
        ConstraintWrapper c1 = ConstraintWrapper.builder()
                .name("C1:4_wheel = yes => type = xdrive")
                .constraints(cstrs)
                .build();
        kb.add(c1);

        counter = model.getNbCstrs();
        //c2
        model.ifThen(
                model.arithm(vars[3],"=",1),
                model.arithm(vars[0],"!=",1)
        );
        cstrs = getConstraints(model, counter, model.getNbCstrs() - 1);
        ConstraintWrapper c2 = ConstraintWrapper.builder()
                .name("skibag = yes => type != city")
                .constraints(cstrs)
                .build();
        kb.add(c2);
        counter  = model.getNbCstrs();
        //c3
        model.ifThen(
                model.arithm(vars[2],"=",1),
                model.arithm(vars[0],"=",1)
        );

        cstrs = getConstraints(model, counter, model.getNbCstrs() - 1);
        ConstraintWrapper c3 = ConstraintWrapper.builder()
                .name("fuel = 4l => type = city")
                .constraints(cstrs)
                .build();
        kb.add(c3);
        //c4
        counter = model.getNbCstrs();
        model.ifThen(
                model.arithm(vars[2],"=",2),
                model.arithm(vars[0],"!=",4)
        );
        cstrs = getConstraints(model, counter, model.getNbCstrs() - 1);
        ConstraintWrapper c4 = ConstraintWrapper.builder()
                .name("fuel = 6l => type != xdrive")
                .constraints(cstrs)
                .build();
        kb.add(c4);
        counter = model.getNbCstrs();

    }

    private static void set_CustomerReq(Model model) {

        //c5
        model.arithm(vars[0], "=", 3).post();
        List<Constraint> cstrs = getConstraints(model, counter, model.getNbCstrs() - 1);
        ConstraintWrapper c5 = ConstraintWrapper.builder()
                .name("C5:type = combi")
                .constraints(cstrs)
                .build();
        cr.add(c5);

        counter = model.getNbCstrs();

        //c6
        model.arithm(vars[2], "=", 1).post();
        cstrs = getConstraints(model, counter, model.getNbCstrs() - 1);
        ConstraintWrapper c6 = ConstraintWrapper.builder()
                .name("C6:fuel = 4l")
                .constraints(cstrs)
                .build();
        cr.add(c6);

        counter = model.getNbCstrs();
        //c7
        model.arithm(vars[4], "=", 1).post();

        cstrs = getConstraints(model, counter, model.getNbCstrs() - 1);
        ConstraintWrapper c7 = ConstraintWrapper.builder()
                .name("C7:4-wheel = yes")
                .constraints(cstrs)
                .build();
        cr.add(c7);
        counter = model.getNbCstrs();
    }

    public static void main(String[] args) {
        // Create a model

        counter = 0;

        cr = new ArrayList<ConstraintWrapper>();
        kb = new ArrayList<ConstraintWrapper>();

        FastDiag fastDiag = new FastDiag();

        createVariables(fastDiag.model);

        createKB_Approach1(fastDiag.model);

        set_CustomerReq(fastDiag.model);

        List<ConstraintWrapper> diagnosis = fastDiag.procedure(cr,kb);

        System.out.println(diagnosis);

        System.out.println("Starting choko solver fastDiag");

        }
}

