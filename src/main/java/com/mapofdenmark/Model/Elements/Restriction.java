package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.Dijkstra.TransportOption;

import java.io.Serial;
import java.io.Serializable;
import java.util.Set;

/**
 * Represents a traffic restriction at an intersection, blocking certain turns
 * from one way to another, optionally with exceptions for some transport modes.
 */
public class Restriction implements Serializable {
    @Serial
    private static final long serialVersionUID = 8723498237498237482L;

    private long from;
    private long to;
    private RestrictionType type;
    private Set<TransportOption> excepted;


    /**
     * Create a restriction disallowing travel from one way to another.
     *
     * @param from  OSM ID of the incoming way
     * @param to    OSM ID of the outgoing way
     * @param type  kind of restriction (e.g., NO_LEFT_TURN)
     */
    public Restriction(long from, long to, RestrictionType type) {
        this.from = from;
        this.to = to;
        this.type = type;
    }

    /**
     * Create a restriction with specific transport modes exempted.
     *
     * @param from      OSM ID of the incoming way
     * @param to        OSM ID of the outgoing way
     * @param type      kind of restriction
     * @param excepted  set of transport options that ignore this restriction
     */
    public Restriction(long from, long to, RestrictionType type, Set<TransportOption> excepted) {
        this.from = from;
        this.to = to;
        this.type = type;
        this.excepted = excepted;
    }

    public long getFrom() {
        return from;
    }

    public long getTo() {
        return to;
    }

    public Set<TransportOption> getExcepted() {
        return excepted;
    }

    public RestrictionType getType() {
        return type;
    }

    /**
     * Readable form for debugging, showing from/to IDs and restriction details.
     *
     * @return a string summary of this restriction
     */
    @Override
    public String toString() {
        return "Restriction{" +
                "from=" + from +
                ", to=" + to +
                ", type=" + type +
                ", excepted=" + excepted +
                '}';
    }
}
