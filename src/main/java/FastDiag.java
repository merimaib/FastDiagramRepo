import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.constraints.Constraint;
import org.chocosolver.solver.variables.IntVar;

import java.util.*;

import java.util.List;

public class FastDiag {

    public Model model;

    public FastDiag()
    {
        model = new Model("FastDiag");
        //AC -> Ckb(knowledge base) union Cr(customer requirements)
        // C -> from algo is Cr
        //

    }

    public List<ConstraintWrapper> procedure(List<ConstraintWrapper> C,List<ConstraintWrapper> Ckb)
    {
        //unpost everything posted
        model.unpost(model.getCstrs());

        if(C.isEmpty() || !solve(Ckb))
        {
            return Collections.emptyList();
        }
        else
        {
            Ckb.addAll(C);
            return FD(Collections.emptyList(),C,Ckb);
        }

    }

    private List<ConstraintWrapper> FD(List<ConstraintWrapper> D,List<ConstraintWrapper> C,List<ConstraintWrapper> AC)
    {
        if(!D.isEmpty() && solve(AC))
        {
            return Collections.emptyList();
        }
        else if (C.size() == 1)
        {
            return C;
        }
        else {
            int k = C.size()/2;
            List<ConstraintWrapper> C1  = new ArrayList<>(C.subList(0, k));
            List<ConstraintWrapper> C2 = new ArrayList<>(C.subList(k, C.size()));

            List<ConstraintWrapper> result = new ArrayList<>(AC);
            result.removeAll(C1);

            List<ConstraintWrapper> D1 = FD(C1,C2,result);

            result = new ArrayList<>(AC);
            result.removeAll(D1);

            List<ConstraintWrapper> D2 = FD(D1,C1,result);

            List<ConstraintWrapper> union = new ArrayList<>(D1);
            union.addAll(D2);   // duplicates will remain

            return union;

        }
    }
    private boolean solve(List<ConstraintWrapper> constraints) {
        // get the Solver object from the Model object
        this.model.unpost(model.getCstrs());

        Solver s = model.getSolver();

        boolean result;

        // post only needed constraints
        constraints.stream().map(c -> c.getConstraints().toArray(new Constraint[0])).forEach(model::post);

        result = s.solve();

        System.out.println("true from solve");

        // unpost all constraints
        model.unpost(model.getCstrs());
        model.getSolver().reset(); // reset the solver

        return result;

    }
}
