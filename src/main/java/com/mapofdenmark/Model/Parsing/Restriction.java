package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Graph.TransportOption;

import java.io.Serial;
import java.io.Serializable;
import java.util.Set;

public class Restriction implements Serializable {
    @Serial
    private static final long serialVersionUID = 8723498237498237482L;

    private long from;
    private long to;
    private RestrictionType type;
    private Set<TransportOption> excepted;


    public Restriction(long from, long to, RestrictionType type) {
        this.from = from;
        this.to = to;
        this.type = type;
    }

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
