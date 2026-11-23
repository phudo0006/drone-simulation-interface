package com.team1.api;

import java.util.List;

/**
 * Represents a paginated response from the API server.
 * Contains metadata about the pagination and a list of results of type T.
 * 
 * @param <T> the type of elements contained in the page
 * @author Minh Phu Do, Hoang Dinh Bach Nguyen
*/
public class Pagination<T> {

  private int count;
  private String next;
  private String previous;
  private List<T> results;

  /**Empty Constructor*/
  public Pagination() {} 

  /**
   * Constructs a Pagination object with the specified count, next URL, previous URL, and list of results.
   * @param count the total number of items available
   * @param next the URL for the next page of results, or null if there is no next page
   * @param previous the URL for the previous page of results, or null if there is no previous page
   * @param results the list of results of type T for the current page
  */
  public Pagination(int count,
                    String next,
                    String previous,
                    List<T> results) {
    
    this.count = count;
    this.next = next;
    this.previous = previous;
    this.results = results;
    
  }

  //Getters
  public int getCount() {
    return count;
  }
  public String getNext() {
    return next;
  }
  public String getPrevious() {
    return previous;
  }
  public List<T> getResults() {
    return results;
  }

  //Setters
  public void setCount(int count) {
    this.count = count;  
  }
  public void setNext(String next) {
    this.next = next;
  }
  public void setPrevious(String previous) {
    this.previous = previous;
  }
  public void setResults(List<T> results) {
    this.results = results;
  }

  /**
   * @return a string representation of the Pagination object
  */
  @Override
  public String toString() {
        return "Pagination [count=" + count + ", next=" + next + ", previous=" + previous + ", results=" + results + "]";
  }
  
}