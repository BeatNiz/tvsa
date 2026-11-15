package android.net;
public class Network { private final int id; public Network(int n){id=n;} @Override public boolean equals(Object n){return n instanceof Network&&((Network)n).id==id;} @Override public int hashCode(){return id;} }
