package io.levendel.Core.StreetCullers;

import io.levendel.Core.Elevation;
import io.levendel.Core.StreetMap;
import io.levendel.Core.StreetNode;
import io.levendel.Core.Algorithms.OverlapCheck;

public class OverlapStreetCuller implements StreetCuller {

    @Override
    public boolean evaluate(StreetNode current, StreetNode proposed, StreetMap streetMap, Elevation elevation) {

        for (StreetNode streetNode : streetMap.getNodes()) {
            for (StreetNode connection : streetMap.getConnections(streetNode)) {
                if (streetNode.equals(current) || connection.equals(current))
                    continue; // streets leaving our own node always touch it
                if (OverlapCheck.lineOverlaps(current, proposed, connection, streetNode))
                    return true;
            }
        }
        return false;
    }
}
