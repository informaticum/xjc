package de.informaticum.xjc.api;

import java.util.Set;

/**
 * This is the service definition for all user-defined sources of custom interface candidates (that shall be
 * {@linkplain InterfaceCandidate#addInterfaceInto(com.sun.codemodel.JDefinedClass) automatically/generically added} to all types
 * {@linkplain InterfaceCandidate#isCompliedBy(com.sun.codemodel.JDefinedClass) matching the interface API}.
 *
 * In order to provide your own service instance, you must both extend this service interface and deploy your service as described by {@link java.util.ServiceLoader}.
 */
public abstract interface InterfaceCandidatesService {

    /**
     * @return all custom interface candidates
     * @see InterfaceCandidate#of(com.sun.codemodel.JDefinedClass)
     * @see InterfaceCandidate#of(Class)
     * @see InterfaceCandidate#of(String)
     */
    public abstract Set<InterfaceCandidate> getInterfaceCandidates();

}
