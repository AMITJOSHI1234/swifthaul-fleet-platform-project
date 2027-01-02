Feature: Trip Planning

  Scenario: Successfully plan a trip
    Given a vehicle is available
    And a driver has a valid licence
    And a route exists
    When I plan a trip
    Then the trip should be created successfully
    And the trip status should be PLANNED

    Scenario: Cannot plan a trip with an unavailable vehicle
      Given a vehicle is unavailable
      And a driver has a valid licence
      And a route exists
      When I plan a trip
      Then trip planning should fail

