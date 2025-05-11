//package Graph;
//
//import com.mapofdenmark.Model.Elements.Bound;
//import com.mapofdenmark.Model.Elements.Node;
//import com.mapofdenmark.Model.Graph.GraphADT.Road;
//import com.mapofdenmark.Model.Graph.GraphADT.RoadTagInfo;
//import com.mapofdenmark.Model.Graph.Pathfinder;
//import com.mapofdenmark.Model.Graph.TransportOption;
//import com.mapofdenmark.Model.Parsing.Restriction;
//import com.mapofdenmark.Model.Parsing.RestrictionType;
//import org.junit.jupiter.api.Test;
//
//import java.lang.reflect.Method;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class PathfinderTurnAllowedTest {
//
//    /**
//     * Helper to call the private turnAllowed(prev,next,isReverse=false).
//     */
//    private boolean turnAllowed(Pathfinder pf, Road prev, Road next) throws Exception {
//        Method m = Pathfinder.class.getDeclaredMethod(
//                "turnAllowed", Road.class, Road.class, boolean.class
//        );
//        m.setAccessible(true);
//        return (Boolean) m.invoke(pf, prev, next, false);
//    }
//
//    @Test
//    void noLeftTurnRestrictionBlocksLeftTurn() throws Exception {
//        // --- 1) Build a “left turn” geometry A→B then B→C north ---
//        RoadTagInfo info = new RoadTagInfo(
//                /*car*/ true, /*bike*/ true, /*walk*/ true,
//                /*forward*/ true, /*backward*/ true,
//                /*maxSpeed*/ 1, false
//        );
//
//        // A→B east
//        List<Node> nodesPrev = new ArrayList<>(List.of(
//                new Node(0f, 0f),
//                new Node(1f, 0f)
//        ));
//        Road prev = new Road(1L, info, nodesPrev, null, new Bound());
//        prev.setFrom(0);
//        prev.setTo(1);
//        prev.purgeToCoords(false);
//
//        // B→C north
//        List<Node> nodesNext = new ArrayList<>(List.of(
//                new Node(1f, 0f),
//                new Node(1f, 1f)
//        ));
//        Road next = new Road(2L, info, nodesNext, null, new Bound());
//        next.setFrom(1);
//        next.setTo(2);
//        next.purgeToCoords(false);
//
//        // --- 2) Attach NO_LEFT_TURN at via-vertex = 1 ---
//        Restriction noLeft = new Restriction(
//                /*from*/      1L,
//                /*viaNode*/   1L,
//                /*to*/        2L,
//                RestrictionType.NO_LEFT_TURN,
//                Collections.emptySet()
//        );
//        noLeft.setViaVertex(1);
//        next.addRestriction(noLeft);
//
//        // --- 3) Stub a Pathfinder in CAR mode and assert blocking ---
//        Pathfinder pf = new Pathfinder(TransportOption.CAR);
//        assertFalse(
//                turnAllowed(pf, prev, next),
//                "NO_LEFT_TURN should block a left turn"
//        );
//    }
//
//    @Test
//    void noLeftTurnDoesNotBlockRightOrStraight() throws Exception {
//        // --- 1) Build a “right-ish/straight” geometry A→B then B→C southeast ---
//        RoadTagInfo info = new RoadTagInfo(
//                true, true, true,
//                true, true,
//                1, false
//        );
//
//        // A→B east
//        List<Node> nodesPrev = new ArrayList<>(List.of(
//                new Node(0f, 0f),
//                new Node(1f, 0f)
//        ));
//        Road prev = new Road(3L, info, nodesPrev, null, new Bound());
//        prev.setFrom(0);
//        prev.setTo(1);
//        prev.purgeToCoords(false);
//
//        // B→C southeast (treated as right/straight)
//        List<Node> nodesNext = new ArrayList<>(List.of(
//                new Node(1f, 0f),
//                new Node(2f, -1f)
//        ));
//        Road next = new Road(4L, info, nodesNext, null, new Bound());
//        next.setFrom(1);
//        next.setTo(2);
//        next.purgeToCoords(false);
//
//        // Attach the same NO_LEFT_TURN restriction
//        Restriction noLeft = new Restriction(
//                3L, 1L, 4L,
//                RestrictionType.NO_LEFT_TURN,
//                Collections.emptySet()
//        );
//        noLeft.setViaVertex(1);
//        next.addRestriction(noLeft);
//
//        // Stub Pathfinder and assert *allowing* this turn
//        Pathfinder pf = new Pathfinder(TransportOption.CAR);
//        assertTrue(
//                turnAllowed(pf, prev, next),
//                "NO_LEFT_TURN should not block a right/straight turn"
//        );
//    }
//}
