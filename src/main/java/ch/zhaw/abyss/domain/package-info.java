/**
 * Domänenschicht mit den reinen Spielregeln: {@code GameRun} nimmt die Kommandos eines Tauchgangs
 * an und gibt die Ereignisse heraus, die Lesesicht {@code RunView} beantwortet alle Abfragen.
 *
 * <p>Erlaubte Abhängigkeiten: nur {@code java.util} und das Paket selbst.
 *
 * <p>Das Paket ist flach, weil die Mitarbeiter paketinterne Felder von {@code GameRun}, {@code
 * Enemy} und den Teilen von {@code Player} lesen; die Gliederung leisten die Bereiche und die
 * Namen:
 *
 * <ul>
 *   <li>Tauchgang und Kampf: {@code GameRun}, {@code RunView}, {@code Combat}, {@code Ballistics}
 *       und ihre Mitarbeiter.
 *   <li>Spieler: {@code Player} und seine Teile, Klassen mit den Präfixen {@code Player}, {@code
 *       Melee} und {@code Move}.
 *   <li>Gegner: {@code Enemy}, {@code EnemyKind}, Klassen mit den Endungen {@code Brain} und {@code
 *       State}.
 *   <li>Wächter: Klassen mit den Präfixen {@code Captain}, {@code Warden}, {@code Brood}, {@code
 *       Reactor} und {@code Empress}, dazu {@code BossBrain} und {@code BossAttack}.
 *   <li>Räume: Klassen mit dem Präfix {@code Room}.
 *   <li>Belohnungen: {@code Rewards}, Klassen mit dem Präfix {@code Offer}, {@code Loot}.
 * </ul>
 */
package ch.zhaw.abyss.domain;
