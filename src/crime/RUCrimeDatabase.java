package crime;

import edu.rutgers.cs112.LL.LLNode;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Students will be analyzing cybercrime incident data using hash tables (with separate chaining)
 * and linked lists to organize and query crime records efficiently. The theme revolves around
 * parsing, storing, and analyzing real-world crime logs from Rutgers University’s public safety
 * database: Daily Crime & Fire Safety Log.
 *
 * @author Anna Lu
 * @author Krish Lenka
 */
public class RUCrimeDatabase {
  private LLNode<Incident>[] incidentTable; // Array of LLNodes
  private int totalIncidents;
  private static final double LOAD_FACTOR_THRESHOLD = 4.0;

  /**
   * Default constructor initializes the hash table with a size of 10. The total number of incidents
   * is set to zero.
   */
  public RUCrimeDatabase() {
    incidentTable = new LLNode[10];
    totalIncidents = 0;
  }

  /**
   * Adds a new incident to the hash table
   *
   * @param incident An incident object which we will use to add to the hash table:
   */
  public void addIncident(Incident incident) {
    int incidentHashNumber = hashFunction(incident.getIncidentNumber());
    LLNode<Incident> node = new LLNode<Incident>(incident);

    if (incidentTable[incidentHashNumber] == null) {
      incidentTable[incidentHashNumber] = node;
    } else {
      LLNode<Incident> temp = incidentTable[incidentHashNumber];
      incidentTable[incidentHashNumber] = node;
      node.setNext(temp);
    }

    totalIncidents++;
    if ((double) totalIncidents / incidentTable.length >= LOAD_FACTOR_THRESHOLD) {
      rehash();
    }
  }

  /**
   * Reads the csv file, creates an Incident object for each line, and calls addIncident().
   *
   * @param filename Path to file containing incident data
   */
  public void buildIncidentTable(String inputfile) {
    StdIn.setFile(inputfile);

    while (!StdIn.isEmpty()) {
      String[] line = StdIn.readLine().split(",");
      Incident newIncident =
          new Incident(
              line[0],
              line[1],
              line[2],
              line[3],
              line[4],
              line[5],
              line[6],
              Category.fromString(line[1]));

      addIncident(newIncident);
    }
  }

  /**
   * Rehashes the incident groups in the hash table. This is called when the load factor exceeds a
   * certain threshold.
   */
  public void rehash() {
    LLNode<Incident>[] oldTable = incidentTable;

    incidentTable = new LLNode[oldTable.length * 2];

    totalIncidents = 0;

    for (int i = 0; i < oldTable.length; i++) {
      LLNode<Incident> current = oldTable[i];
      while (current != null) {
        addIncident(current.getData());
        current = current.getNext();
      }
    }
  }

  /**
   * Deletes an incident based on its incident number.
   *
   * @param incidentNumber The incident number of the incident to delete
   */
  public void deleteIncident(String incidentNumber) {
    int index = hashFunction(incidentNumber);
    LLNode<Incident> current = incidentTable[index];
    LLNode<Incident> prev = null;

    while (current != null) {
      if (current.getData().getIncidentNumber().equals(incidentNumber)) {
        if (prev == null) {
          incidentTable[index] = current.getNext();
        } else {
          prev.setNext(current.getNext());
        }
        totalIncidents--;
        return; // done after deleting one
      }

      prev = current;
      current = current.getNext();
    }
  }

  /**
   * Iterates over another RUCrimeDatabase's incident table, and adds its incidents to this table IF
   * they do not already exist.
   *
   * @param other RUCrimeDatabase to copy new incidents from
   */
  public void join(RUCrimeDatabase other) {
    LLNode<Incident>[] otherTable = other.getIncidentTable();

    for (int i = 0; i < otherTable.length; i++) {
      LLNode<Incident> node = otherTable[i];

      while (node != null) {

        if (!containsIncident(node.getData().getIncidentNumber())) {
          addIncident(node.getData());
        }

        node = node.getNext();
      }
    }
  }

  private boolean containsIncident(String incidentNumber) {
    int index = hashFunction(incidentNumber);
    LLNode<Incident> current = incidentTable[index];

    while (current != null) {
      if (current.getData().getIncidentNumber().equals(incidentNumber)) {
        return true;
      }
      current = current.getNext();
    }
    return false;
  }

  /**
   * Returns a list of the top K locations with the most incidents If K > numLocations, return all
   * locations
   *
   * @return ArrayList<String> containing the top K locations
   */
  public ArrayList<String> topKLocations(int K) {
    String[] locations = {
      "ACADEMIC",
      "CAMPUS SERVICES",
      "OTHER",
      "PARKING LOT",
      "RECREATION",
      "RESIDENTIAL",
      "STREET/ROADWAY"
    };
    int[] counts = new int[locations.length];

    for (int i = 0; i < incidentTable.length; i++) {
      LLNode<Incident> node = incidentTable[i];

      while (node != null) {
        switch (node.getData().getGeneralLocation()) {
          case "ACADEMIC":
            counts[0]++;
            break;
          case "CAMPUS SERVICES":
            counts[1]++;
            break;
          case "OTHER":
            counts[2]++;
            break;
          case "PARKING LOT":
            counts[3]++;
            break;
          case "RECREATION":
            counts[4]++;
            break;
          case "RESIDENTIAL":
            counts[5]++;
            break;
          case "STREET/ROADWAY":
            counts[6]++;
            break;
          default:
            break;
        }

        node = node.getNext();
      }
    }

    int counter = K;
    ArrayList<String> topKLocs = new ArrayList<String>();

    if (counter > locations.length) {
      for (String string : locations) {
        topKLocs.add(string);
      }
      return topKLocs;
    }

    while (counter > 0) {
      int maxIndex = 0;

      for (int i = 0; i < counts.length; i++) {
        if (counts[i] > counts[maxIndex]) {
          maxIndex = i;
        }
      }

      topKLocs.add(locations[maxIndex]);
      counts[maxIndex] = 0;
      counter--;
    }

    return topKLocs;
  }

  /**
   * Returns the percentage of incidents for every category. Categories: Property, Violent,
   * Mischief, Trespass, or Other
   *
   * @return A HashMap<Category, Double> with percentage of incidents of each category
   */
  public HashMap<Category, Double> natureBreakdown() {
    HashMap<Category, Double> categoryMap = new HashMap<Category, Double>();

    for (Category categoryKey : Category.values()) {
      categoryMap.put(categoryKey, 0.0);
    }
  
    for (int i = 0; i < incidentTable.length; i++) {
      LLNode<Incident> current = incidentTable[i];

      while (current != null) {
        Category category = current.getData().getCategory();
        categoryMap.put(category, categoryMap.get(category) + 1);
        current = current.getNext();
      }
    }

    for (Category categoryKey : categoryMap.keySet()) {
      categoryMap.put(categoryKey, (categoryMap.get(categoryKey)/totalIncidents)*100);
    }

    return categoryMap;
  }

  // Given methods
  /**
   * DO NOT MODIFY THIS METHOD. Returns the hash table array for inspection/testing
   *
   * @return The array of LLNode<IncidentGroup> representing the hash table
   */
  public LLNode<Incident>[] getIncidentTable() {
    return incidentTable;
  }

  public void setIncidentTable(LLNode<Incident>[] incidentTable) {
    this.incidentTable = incidentTable;
  }

  public int numberOfIncidents() {
    return totalIncidents;
  }

  /**
   * DO NOT MODIFY THIS METHOD. Returns the index in the hash table for a given incident number.
   *
   * @return The index in the hash table for the incident number
   * @param incidentNumber The incident number to hash
   */
  private int hashFunction(String incidentNumber) {
    String last5Digits = incidentNumber.substring(Math.max(0, incidentNumber.length() - 5));
    int val = Integer.parseInt(last5Digits) % incidentTable.length;
    // System.out.println("Hashing incident number: " + last5Digits + " val: " +
    // val);
    return val;
  }
}
