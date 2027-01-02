package ma.emsi.reparation.portailclient.service;

import entity.Ticket;

public interface IGestionPortail {
    Ticket rechercher(String code) throws Exception;
}
